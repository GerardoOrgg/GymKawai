package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.gymKawai.controller.dto.RequestEntradaDto;
import utez.edu.mx.gymKawai.controller.dto.RequestVisitaDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.contrato.Contrato;
import utez.edu.mx.gymKawai.model.entrada.Entrada;
import utez.edu.mx.gymKawai.model.visita.Visita;
import utez.edu.mx.gymKawai.repository.cliente.ClienteRepository;
import utez.edu.mx.gymKawai.repository.contrato.ContratoRepository;
import utez.edu.mx.gymKawai.repository.entrada.EntradaRepository;
import utez.edu.mx.gymKawai.repository.visita.VisitaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class AccesoService {

    public static final String VISITA_SUELTA = "SUELTA";
    public static final String VISITA_GRATIS = "GRATIS";

    private final EntradaRepository entradaRepository;
    private final VisitaRepository visitaRepository;
    private final ClienteRepository clienteRepository;
    private final ContratoRepository contratoRepository;
    private final EstadoPagoService estadoPagoService;

    public AccesoService(EntradaRepository entradaRepository, VisitaRepository visitaRepository,
                         ClienteRepository clienteRepository, ContratoRepository contratoRepository,
                         EstadoPagoService estadoPagoService) {
        this.entradaRepository = entradaRepository;
        this.visitaRepository = visitaRepository;
        this.clienteRepository = clienteRepository;
        this.contratoRepository = contratoRepository;
        this.estadoPagoService = estadoPagoService;
    }

    @Transactional
    public Entrada registrarEntrada(RequestEntradaDto payload) {
        Cliente cliente = clienteRepository.findByCurp(payload.getCurp().toUpperCase())
                .orElseThrow(() -> new NotFoundException("No hay un cliente con esa CURP"));
        cliente = estadoPagoService.actualizarCliente(cliente);

        if (cliente.getEstado().equals(EstadoPagoService.CLIENTE_BLOQUEADO)) {
            throw new BusinessException("El cliente esta bloqueado, no puede entrar");
        }
        Contrato contrato = contratoRepository
                .findFirstByClienteIdAndEstadoIn(cliente.getId(), List.of(EstadoPagoService.CONTRATO_ACTIVO))
                .orElseThrow(() -> new BusinessException("El cliente no tiene un plan activo"));
        if (contrato.getFechaInicio().isAfter(LocalDate.now())) {
            throw new BusinessException("El plan del cliente todavia no inicia");
        }

        Entrada entrada = new Entrada();
        entrada.setCliente(cliente);
        entrada.setContrato(contrato);
        entrada.setFechaHora(LocalDateTime.now());
        return entradaRepository.save(entrada);
    }

    public List<Entrada> listarEntradasDelDia(LocalDate fecha) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        return entradaRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
    }

    public List<Entrada> listarEntradasCliente(Long idCliente) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new NotFoundException("El cliente no existe");
        }
        return entradaRepository.findByClienteIdOrderByFechaHoraDesc(idCliente);
    }

    @Transactional
    public Visita registrarVisita(RequestVisitaDto payload) {
        String curp = payload.getCurp().toUpperCase();

        Optional<Cliente> persona = clienteRepository.findByCurp(curp);
        if (persona.isPresent()) {
            Cliente cliente = estadoPagoService.actualizarCliente(persona.get());
            if (cliente.getEstado().equals(EstadoPagoService.CLIENTE_BLOQUEADO)) {
                throw new BusinessException("La CURP pertenece a una persona bloqueada, no se registra la visita");
            }
            Optional<Contrato> planActivo = contratoRepository
                    .findFirstByClienteIdAndEstadoIn(cliente.getId(), List.of(EstadoPagoService.CONTRATO_ACTIVO));
            if (planActivo.isPresent() && !planActivo.get().getFechaInicio().isAfter(LocalDate.now())) {
                throw new BusinessException("La CURP tiene un plan activo, registra una entrada en lugar de una visita");
            }
        }

        Visita visita = new Visita();
        visita.setCurp(curp);
        visita.setNombre(payload.getNombre());
        visita.setTipo(payload.getTipo());
        visita.setFechaHora(LocalDateTime.now());

        if (payload.getTipo().equals(VISITA_GRATIS)) {
            if (payload.getCurpTitular() == null || payload.getCurpTitular().isBlank()) {
                throw new BusinessException("Para una visita gratis indica la CURP del titular del plan");
            }
            String curpTitular = payload.getCurpTitular().toUpperCase();
            if (curpTitular.equals(curp)) {
                throw new BusinessException("El titular del plan registra entrada, no visita");
            }
            Cliente titular = clienteRepository.findByCurp(curpTitular)
                    .orElseThrow(() -> new NotFoundException("No hay un cliente titular con esa CURP"));
            titular = estadoPagoService.actualizarCliente(titular);
            if (titular.getEstado().equals(EstadoPagoService.CLIENTE_BLOQUEADO)) {
                throw new BusinessException("El titular del plan esta bloqueado");
            }
            Contrato contrato = contratoRepository
                    .findFirstByClienteIdAndEstadoIn(titular.getId(), List.of(EstadoPagoService.CONTRATO_ACTIVO))
                    .orElseThrow(() -> new BusinessException("El titular no tiene un plan activo"));
            if (contrato.getFechaInicio().isAfter(LocalDate.now())) {
                throw new BusinessException("El plan del titular todavia no inicia, no tiene visitas gratis");
            }

            YearMonth mes = YearMonth.now();
            long usadas = visitaRepository.countByContratoIdAndTipoAndFechaHoraBetween(contrato.getId(), VISITA_GRATIS,
                    mes.atDay(1).atStartOfDay(), mes.plusMonths(1).atDay(1).atStartOfDay());
            if (usadas >= contrato.getVisitasGratisMes()) {
                throw new BusinessException("Ya se agotaron las visitas gratis del mes de este plan");
            }
            visita.setContrato(contrato);
        } else {
            if (payload.getMonto() == null) {
                throw new BusinessException("Indica el monto de la visita suelta");
            }
            visita.setMonto(payload.getMonto());
        }
        return visitaRepository.save(visita);
    }

    public List<Visita> listarVisitasDelDia(LocalDate fecha) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        return visitaRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
    }

    public List<Visita> listarVisitasCurp(String curp) {
        return visitaRepository.findByCurpOrderByFechaHoraDesc(curp.toUpperCase());
    }

    public long visitasGratisDisponibles(Long idContrato) {
        Contrato contrato = contratoRepository.findById(idContrato)
                .orElseThrow(() -> new NotFoundException("El contrato no existe"));
        YearMonth mes = YearMonth.now();
        long usadas = visitaRepository.countByContratoIdAndTipoAndFechaHoraBetween(contrato.getId(), VISITA_GRATIS,
                mes.atDay(1).atStartOfDay(), mes.plusMonths(1).atDay(1).atStartOfDay());
        return Math.max(0, contrato.getVisitasGratisMes() - usadas);
    }
}
