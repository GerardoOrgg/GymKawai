package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestPlanDto;
import utez.edu.mx.gymKawai.controller.dto.RequestPromocionDto;
import utez.edu.mx.gymKawai.model.plan.PlanMensual;
import utez.edu.mx.gymKawai.model.promocion.Promocion;
import utez.edu.mx.gymKawai.security.Roles;
import utez.edu.mx.gymKawai.service.PlanService;
import utez.edu.mx.gymKawai.service.PromocionService;

import java.util.List;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class PlanController {

    private final PlanService planService;
    private final PromocionService promocionService;

    public PlanController(PlanService planService, PromocionService promocionService) {
        this.planService = planService;
        this.promocionService = promocionService;
    }

    @Roles(Roles.ADMINISTRADOR)
    @PostMapping("/crear-plan")
    public ResponseEntity<PlanMensual> crearPlan(@RequestBody @Valid RequestPlanDto payload) {
        return ResponseEntity.status(201).body(planService.crearPlan(payload));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-planes")
    public ResponseEntity<List<PlanMensual>> listarPlanes() {
        return ResponseEntity.status(200).body(planService.listarPlanes());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-planes-activos")
    public ResponseEntity<List<PlanMensual>> listarPlanesActivos() {
        return ResponseEntity.status(200).body(planService.listarPlanesActivos());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/consultar-plan/{id}")
    public ResponseEntity<PlanMensual> consultarPlan(@PathVariable Long id) {
        return ResponseEntity.status(200).body(planService.consultarPlan(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PutMapping("/actualizar-plan/{id}")
    public ResponseEntity<PlanMensual> actualizarPlan(@PathVariable Long id, @RequestBody @Valid RequestPlanDto payload) {
        return ResponseEntity.status(200).body(planService.actualizarPlan(id, payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PatchMapping("/cambiar-estado-plan/{id}")
    public ResponseEntity<PlanMensual> cambiarEstadoPlan(@PathVariable Long id) {
        return ResponseEntity.status(200).body(planService.cambiarEstadoPlan(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PostMapping("/crear-promocion")
    public ResponseEntity<Promocion> crearPromocion(@RequestBody @Valid RequestPromocionDto payload) {
        return ResponseEntity.status(201).body(promocionService.crearPromocion(payload));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-promociones")
    public ResponseEntity<List<Promocion>> listarPromociones() {
        return ResponseEntity.status(200).body(promocionService.listarPromociones());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-promociones-vigentes")
    public ResponseEntity<List<Promocion>> listarPromocionesVigentes() {
        return ResponseEntity.status(200).body(promocionService.listarPromocionesVigentes());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/promociones-plan/{id}")
    public ResponseEntity<List<Promocion>> listarPromocionesVigentesPlan(@PathVariable Long id) {
        return ResponseEntity.status(200).body(promocionService.listarPromocionesVigentesPlan(id));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/consultar-promocion/{id}")
    public ResponseEntity<Promocion> consultarPromocion(@PathVariable Long id) {
        return ResponseEntity.status(200).body(promocionService.consultarPromocion(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PutMapping("/actualizar-promocion/{id}")
    public ResponseEntity<Promocion> actualizarPromocion(@PathVariable Long id, @RequestBody @Valid RequestPromocionDto payload) {
        return ResponseEntity.status(200).body(promocionService.actualizarPromocion(id, payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PatchMapping("/cambiar-estado-promocion/{id}")
    public ResponseEntity<Promocion> cambiarEstadoPromocion(@PathVariable Long id) {
        return ResponseEntity.status(200).body(promocionService.cambiarEstadoPromocion(id));
    }
}
