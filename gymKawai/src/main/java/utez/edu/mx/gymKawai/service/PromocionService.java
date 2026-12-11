package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.RequestPromocionDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.plan.PlanMensual;
import utez.edu.mx.gymKawai.model.promocion.Promocion;
import utez.edu.mx.gymKawai.repository.plan.PlanMensualRepository;
import utez.edu.mx.gymKawai.repository.promocion.PromocionRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PromocionService {

    private final PromocionRepository promocionRepository;
    private final PlanMensualRepository planRepository;

    public PromocionService(PromocionRepository promocionRepository, PlanMensualRepository planRepository) {
        this.promocionRepository = promocionRepository;
        this.planRepository = planRepository;
    }

    public Promocion crearPromocion(RequestPromocionDto payload) {
        Promocion promocion = new Promocion();
        llenarPromocion(promocion, payload);
        promocion.setActivo(true);
        return promocionRepository.save(promocion);
    }

    public List<Promocion> listarPromociones() {
        return promocionRepository.findAll();
    }

    public List<Promocion> listarPromocionesVigentes() {
        LocalDate hoy = LocalDate.now();
        return promocionRepository.findByActivoTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(hoy, hoy);
    }

    public List<Promocion> listarPromocionesVigentesPlan(Long idPlan) {
        if (!planRepository.existsById(idPlan)) {
            throw new NotFoundException("El plan no existe");
        }
        return listarPromocionesVigentes().stream()
                .filter(p -> p.getPlanes().stream().anyMatch(plan -> plan.getId().equals(idPlan)))
                .toList();
    }

    public Promocion consultarPromocion(Long idPromocion) {
        return promocionRepository.findById(idPromocion)
                .orElseThrow(() -> new NotFoundException("La promocion no existe"));
    }

    public Promocion actualizarPromocion(Long idPromocion, RequestPromocionDto payload) {
        Promocion promocion = consultarPromocion(idPromocion);
        llenarPromocion(promocion, payload);
        return promocionRepository.save(promocion);
    }

    public Promocion cambiarEstadoPromocion(Long idPromocion) {
        Promocion promocion = consultarPromocion(idPromocion);
        promocion.setActivo(!promocion.isActivo());
        return promocionRepository.save(promocion);
    }

    private void llenarPromocion(Promocion promocion, RequestPromocionDto payload) {
        if (payload.getFechaFin().isBefore(payload.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser antes de la fecha de inicio");
        }
        Set<PlanMensual> planes = new HashSet<>();
        if (payload.getIdPlanes() != null) {
            for (Long idPlan : payload.getIdPlanes()) {
                PlanMensual plan = planRepository.findById(idPlan)
                        .orElseThrow(() -> new NotFoundException("El plan " + idPlan + " no existe"));
                planes.add(plan);
            }
        }
        promocion.setNombre(payload.getNombre());
        promocion.setDescripcion(payload.getDescripcion());
        promocion.setPorcentajeDescuento(payload.getPorcentajeDescuento());
        promocion.setFechaInicio(payload.getFechaInicio());
        promocion.setFechaFin(payload.getFechaFin());
        promocion.setPlanes(planes);
    }
}
