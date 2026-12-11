package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.gymKawai.controller.dto.RequestCrearContratoDto;
import utez.edu.mx.gymKawai.controller.dto.ResponseEstadoCuentaDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.contrato.Contrato;
import utez.edu.mx.gymKawai.model.plan.PlanMensual;
import utez.edu.mx.gymKawai.model.promocion.Promocion;
import utez.edu.mx.gymKawai.repository.cliente.ClienteRepository;
import utez.edu.mx.gymKawai.repository.contrato.ContratoRepository;
import utez.edu.mx.gymKawai.repository.plan.PlanMensualRepository;
import utez.edu.mx.gymKawai.repository.promocion.PromocionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ContratoService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final PlanMensualRepository planRepository;
    private final PromocionRepository promocionRepository;
    private final EstadoPagoService estadoPagoService;

    public ContratoService(ContratoRepository contratoRepository, ClienteRepository clienteRepository,
                           PlanMensualRepository planRepository, PromocionRepository promocionRepository,
                           EstadoPagoService estadoPagoService) {
        this.contratoRepository = contratoRepository;
        this.clienteRepository = clienteRepository;
        this.planRepository = planRepository;
        this.promocionRepository = promocionRepository;
        this.estadoPagoService = estadoPagoService;
    }

    @Transactional
    public Contrato crearContrato(RequestCrearContratoDto payload) {
        Cliente cliente = clienteRepository.findById(payload.getIdCliente())
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));
        PlanMensual plan = planRepository.findById(payload.getIdPlan())
                .orElseThrow(() -> new NotFoundException("El plan no existe"));

        cliente = estadoPagoService.actualizarCliente(cliente);
        if (cliente.getEstado().equals(EstadoPagoService.CLIENTE_BLOQUEADO)) {
            throw new BusinessException("El cliente esta bloqueado");
        }
        if (contratoRepository.findFirstByClienteIdAndEstadoIn(cliente.getId(), EstadoPagoService.CONTRATO_VIGENTE).isPresent()) {
            throw new BusinessException("El cliente ya tiene un plan contratado");
        }
        if (!plan.isActivo()) {
            throw new BusinessException("El plan no esta activo");
        }

        LocalDate hoy = LocalDate.now();
        LocalDate inicio = payload.getFechaInicio() == null ? hoy : payload.getFechaInicio();
        if (inicio.isBefore(hoy)) {
            throw new BusinessException("La fecha de inicio no puede ser anterior a hoy");
        }

        BigDecimal precio = plan.getPrecioMensual();
        Promocion promocion = null;
        if (payload.getIdPromocion() != null) {
            promocion = promocionRepository.findById(payload.getIdPromocion())
                    .orElseThrow(() -> new NotFoundException("La promocion no existe"));
            if (!promocion.isActivo() || hoy.isBefore(promocion.getFechaInicio()) || hoy.isAfter(promocion.getFechaFin())) {
                throw new BusinessException("La promocion no esta vigente");
            }
            boolean aplica = promocion.getPlanes().stream().anyMatch(p -> p.getId().equals(plan.getId()));
            if (!aplica) {
                throw new BusinessException("La promocion no aplica para este plan");
            }
            BigDecimal descuento = precio.multiply(promocion.getPorcentajeDescuento()).divide(CIEN, 2, RoundingMode.HALF_UP);
            precio = precio.subtract(descuento);
        }

        Contrato contrato = new Contrato();
        contrato.setCliente(cliente);
        contrato.setPlan(plan);
        contrato.setPromocion(promocion);
        contrato.setFechaInicio(inicio);
        contrato.setPrecioAcordado(precio.setScale(2, RoundingMode.HALF_UP));
        contrato.setMesesFidelidad(plan.getMesesFidelidad());
        contrato.setPorcentajePenalizacion(plan.getPorcentajePenalizacion());
        contrato.setVisitasGratisMes(plan.getVisitasGratisMes());
        contrato.setEstado(EstadoPagoService.CONTRATO_ACTIVO);
        contrato = contratoRepository.save(contrato);

        estadoPagoService.actualizarCliente(cliente);
        return contrato;
    }

    public List<Contrato> listarContratos() {
        estadoPagoService.revisarTodos();
        return contratoRepository.findAll();
    }

    public Contrato consultarContrato(Long idContrato) {
        Contrato contrato = contratoRepository.findById(idContrato)
                .orElseThrow(() -> new NotFoundException("El contrato no existe"));
        return estadoPagoService.actualizarContrato(contrato);
    }

    public List<Contrato> consultarContratosCliente(Long idCliente) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));
        estadoPagoService.actualizarCliente(cliente);
        return contratoRepository.findByClienteId(idCliente);
    }

    public ResponseEstadoCuentaDto estadoCuenta(Long idContrato) {
        return estadoPagoService.estadoCuenta(consultarContrato(idContrato));
    }

    @Transactional
    public Contrato cancelarContrato(Long idContrato) {
        Contrato contrato = contratoRepository.findById(idContrato)
                .orElseThrow(() -> new NotFoundException("El contrato no existe"));
        if (contrato.getEstado().equals(EstadoPagoService.CONTRATO_CANCELADO)) {
            throw new BusinessException("El contrato ya esta cancelado");
        }

        LocalDate hoy = LocalDate.now();
        long mesesCumplidos = hoy.isBefore(contrato.getFechaInicio()) ? 0
                : ChronoUnit.MONTHS.between(contrato.getFechaInicio(), hoy);
        long faltantes = contrato.getMesesFidelidad() - mesesCumplidos;

        if (faltantes > 0) {
            BigDecimal penalizacion = contrato.getPrecioAcordado()
                    .multiply(contrato.getPorcentajePenalizacion())
                    .divide(CIEN, 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(faltantes));
            contrato.setCancelacionAnticipada(true);
            contrato.setMontoPenalizacion(penalizacion);
        } else {
            contrato.setCancelacionAnticipada(false);
            contrato.setMontoPenalizacion(BigDecimal.ZERO);
        }
        contrato.setEstado(EstadoPagoService.CONTRATO_CANCELADO);
        contrato.setFechaCancelacion(hoy);
        contrato = contratoRepository.save(contrato);

        estadoPagoService.actualizarCliente(contrato.getCliente());
        return contrato;
    }

    public void revisarPagos() {
        estadoPagoService.revisarTodos();
    }
}
