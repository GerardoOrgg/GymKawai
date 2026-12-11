package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.gymKawai.controller.dto.RequestRegistrarPagoDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.contrato.Contrato;
import utez.edu.mx.gymKawai.model.pago.Pago;
import utez.edu.mx.gymKawai.repository.contrato.ContratoRepository;
import utez.edu.mx.gymKawai.repository.pago.PagoRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ContratoRepository contratoRepository;
    private final EstadoPagoService estadoPagoService;

    public PagoService(PagoRepository pagoRepository, ContratoRepository contratoRepository,
                       EstadoPagoService estadoPagoService) {
        this.pagoRepository = pagoRepository;
        this.contratoRepository = contratoRepository;
        this.estadoPagoService = estadoPagoService;
    }

    @Transactional
    public Pago registrarPago(RequestRegistrarPagoDto payload) {
        Contrato contrato = contratoRepository.findById(payload.getIdContrato())
                .orElseThrow(() -> new NotFoundException("El contrato no existe"));
        YearMonth mes = YearMonth.parse(payload.getMesCubierto());
        if (contrato.getEstado().equals(EstadoPagoService.CONTRATO_CANCELADO)
                && !estadoPagoService.mesesAdeudo(contrato).contains(mes.toString())) {
            throw new BusinessException("El contrato esta cancelado, solo se pueden pagar los meses que quedaron a deber");
        }
        if (mes.isBefore(YearMonth.from(contrato.getFechaInicio()))) {
            throw new BusinessException("El mes es anterior al inicio del contrato");
        }
        if (pagoRepository.existsByContratoIdAndMesCubierto(contrato.getId(), mes.toString())) {
            throw new BusinessException("Ese mes ya fue pagado");
        }

        Pago pago = new Pago();
        pago.setContrato(contrato);
        pago.setMesCubierto(mes.toString());
        pago.setMonto(contrato.getPrecioAcordado());
        pago.setFechaCobro(LocalDate.now());
        pago.setFormaPago(payload.getFormaPago());
        pago = pagoRepository.save(pago);

        estadoPagoService.actualizarCliente(contrato.getCliente());
        return pago;
    }

    public List<Pago> consultarPagosContrato(Long idContrato) {
        if (!contratoRepository.existsById(idContrato)) {
            throw new NotFoundException("El contrato no existe");
        }
        return pagoRepository.findByContratoId(idContrato);
    }

    public List<Pago> listarPagos() {
        return pagoRepository.findAll();
    }
}
