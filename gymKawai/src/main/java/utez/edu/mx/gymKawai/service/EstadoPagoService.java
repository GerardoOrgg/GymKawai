package utez.edu.mx.gymKawai.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.ResponseEstadoCuentaDto;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.contrato.Contrato;
import utez.edu.mx.gymKawai.model.pago.Pago;
import utez.edu.mx.gymKawai.repository.cliente.ClienteRepository;
import utez.edu.mx.gymKawai.repository.contrato.ContratoRepository;
import utez.edu.mx.gymKawai.repository.pago.PagoRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class EstadoPagoService {

    public static final String CONTRATO_ACTIVO = "ACTIVO";
    public static final String CONTRATO_BLOQUEADO = "BLOQUEADO";
    public static final String CONTRATO_CANCELADO = "CANCELADO";

    public static final String CLIENTE_SIN_PLAN = "SIN_PLAN";
    public static final String CLIENTE_ACTIVO = "ACTIVO";
    public static final String CLIENTE_BLOQUEADO = "BLOQUEADO";
    public static final String CLIENTE_CANCELADO = "CANCELADO";

    public static final Set<String> CONTRATO_VIGENTE = Set.of(CONTRATO_ACTIVO, CONTRATO_BLOQUEADO);

    public static final int DIAS_TOLERANCIA = 3;

    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final PagoRepository pagoRepository;

    public EstadoPagoService(ContratoRepository contratoRepository, ClienteRepository clienteRepository,
                             PagoRepository pagoRepository) {
        this.contratoRepository = contratoRepository;
        this.clienteRepository = clienteRepository;
        this.pagoRepository = pagoRepository;
    }

    public LocalDate fechaPago(Contrato contrato, YearMonth mes) {
        int dia = Math.min(contrato.getFechaInicio().getDayOfMonth(), mes.lengthOfMonth());
        return mes.atDay(dia);
    }

    public List<String> mesesPagados(Contrato contrato) {
        List<String> meses = new ArrayList<>();
        for (Pago pago : pagoRepository.findByContratoId(contrato.getId())) {
            meses.add(pago.getMesCubierto());
        }
        meses.sort(String::compareTo);
        return meses;
    }

    public List<String> mesesVencidos(Contrato contrato, LocalDate hoy) {
        List<String> pagados = mesesPagados(contrato);
        List<String> vencidos = new ArrayList<>();
        YearMonth mes = YearMonth.from(contrato.getFechaInicio());
        YearMonth actual = YearMonth.from(hoy);
        while (!mes.isAfter(actual)) {
            LocalDate limite = fechaPago(contrato, mes).plusDays(DIAS_TOLERANCIA);
            if (hoy.isAfter(limite) && !pagados.contains(mes.toString())) {
                vencidos.add(mes.toString());
            }
            mes = mes.plusMonths(1);
        }
        return vencidos;
    }

    public List<String> mesesAdeudo(Contrato contrato) {
        if (contrato.getEstado().equals(CONTRATO_CANCELADO)) {
            if (contrato.getFechaCancelacion() == null) {
                return List.of();
            }
            return mesesVencidos(contrato, contrato.getFechaCancelacion());
        }
        return mesesVencidos(contrato, LocalDate.now());
    }

    public boolean tieneAdeudoCancelado(Long idCliente) {
        for (Contrato contrato : contratoRepository.findByClienteId(idCliente)) {
            if (contrato.getEstado().equals(CONTRATO_CANCELADO) && !mesesAdeudo(contrato).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public Contrato actualizarContrato(Contrato contrato) {
        if (contrato.getEstado().equals(CONTRATO_CANCELADO)) {
            return contrato;
        }
        String nuevoEstado = mesesVencidos(contrato, LocalDate.now()).isEmpty() ? CONTRATO_ACTIVO : CONTRATO_BLOQUEADO;
        if (!nuevoEstado.equals(contrato.getEstado())) {
            contrato.setEstado(nuevoEstado);
            contrato = contratoRepository.save(contrato);
        }
        return contrato;
    }

    public Cliente actualizarCliente(Cliente cliente) {
        Optional<Contrato> vigente = contratoRepository.findFirstByClienteIdAndEstadoIn(cliente.getId(), CONTRATO_VIGENTE);
        String estado;
        if (vigente.isPresent()) {
            Contrato contrato = actualizarContrato(vigente.get());
            estado = contrato.getEstado().equals(CONTRATO_BLOQUEADO) ? CLIENTE_BLOQUEADO : CLIENTE_ACTIVO;
        } else if (contratoRepository.findByClienteId(cliente.getId()).isEmpty()) {
            estado = CLIENTE_SIN_PLAN;
        } else {
            estado = CLIENTE_CANCELADO;
        }
        if (cliente.isBloqueoManual() || tieneAdeudoCancelado(cliente.getId())) {
            estado = CLIENTE_BLOQUEADO;
        }
        if (!estado.equals(cliente.getEstado())) {
            cliente.setEstado(estado);
            cliente = clienteRepository.save(cliente);
        }
        return cliente;
    }

    @Scheduled(cron = "0 5 0 * * *")
    public void revisarTodos() {
        for (Cliente cliente : clienteRepository.findAll()) {
            actualizarCliente(cliente);
        }
    }

    public ResponseEstadoCuentaDto estadoCuenta(Contrato contrato) {
        LocalDate hoy = LocalDate.now();
        YearMonth actual = YearMonth.from(hoy);
        List<String> pagados = mesesPagados(contrato);
        ResponseEstadoCuentaDto respuesta = new ResponseEstadoCuentaDto();
        respuesta.setIdContrato(contrato.getId());
        respuesta.setEstado(contrato.getEstado());
        respuesta.setMesesPagados(pagados);
        respuesta.setMesesVencidos(mesesAdeudo(contrato));
        respuesta.setMesActual(actual.toString());
        if (!actual.isBefore(YearMonth.from(contrato.getFechaInicio()))) {
            LocalDate fechaPago = fechaPago(contrato, actual);
            respuesta.setFechaPagoMesActual(fechaPago);
            respuesta.setFechaLimiteMesActual(fechaPago.plusDays(DIAS_TOLERANCIA));
        }
        respuesta.setMesActualPagado(pagados.contains(actual.toString()));
        return respuesta;
    }
}
