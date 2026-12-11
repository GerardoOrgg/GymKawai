package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.RequestPlanDto;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.plan.PlanMensual;
import utez.edu.mx.gymKawai.repository.plan.PlanMensualRepository;

import java.util.List;

@Service
public class PlanService {

    private final PlanMensualRepository planRepository;

    public PlanService(PlanMensualRepository planRepository) {
        this.planRepository = planRepository;
    }

    public PlanMensual crearPlan(RequestPlanDto payload) {
        PlanMensual plan = new PlanMensual();
        llenarPlan(plan, payload);
        plan.setActivo(true);
        return planRepository.save(plan);
    }

    public List<PlanMensual> listarPlanes() {
        return planRepository.findAll();
    }

    public List<PlanMensual> listarPlanesActivos() {
        return planRepository.findByActivoTrue();
    }

    public PlanMensual consultarPlan(Long idPlan) {
        return planRepository.findById(idPlan)
                .orElseThrow(() -> new NotFoundException("El plan no existe"));
    }

    public PlanMensual actualizarPlan(Long idPlan, RequestPlanDto payload) {
        PlanMensual plan = consultarPlan(idPlan);
        llenarPlan(plan, payload);
        return planRepository.save(plan);
    }

    public PlanMensual cambiarEstadoPlan(Long idPlan) {
        PlanMensual plan = consultarPlan(idPlan);
        plan.setActivo(!plan.isActivo());
        return planRepository.save(plan);
    }

    private void llenarPlan(PlanMensual plan, RequestPlanDto payload) {
        plan.setNombre(payload.getNombre());
        plan.setPrecioMensual(payload.getPrecioMensual());
        plan.setMesesFidelidad(payload.getMesesFidelidad());
        plan.setPorcentajePenalizacion(payload.getPorcentajePenalizacion());
        plan.setVisitasGratisMes(payload.getVisitasGratisMes());
    }
}
