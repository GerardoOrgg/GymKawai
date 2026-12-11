package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestEntradaDto;
import utez.edu.mx.gymKawai.controller.dto.RequestVisitaDto;
import utez.edu.mx.gymKawai.model.entrada.Entrada;
import utez.edu.mx.gymKawai.model.visita.Visita;
import utez.edu.mx.gymKawai.security.Roles;
import utez.edu.mx.gymKawai.service.AccesoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class AccesoController {

    private final AccesoService accesoService;

    public AccesoController(AccesoService accesoService) {
        this.accesoService = accesoService;
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/registrar-entrada")
    public ResponseEntity<Entrada> registrarEntrada(@RequestBody @Valid RequestEntradaDto payload) {
        return ResponseEntity.status(201).body(accesoService.registrarEntrada(payload));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/listar-entradas")
    public ResponseEntity<List<Entrada>> listarEntradas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.status(200).body(accesoService.listarEntradasDelDia(fecha));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/entradas-cliente/{id}")
    public ResponseEntity<List<Entrada>> listarEntradasCliente(@PathVariable Long id) {
        return ResponseEntity.status(200).body(accesoService.listarEntradasCliente(id));
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/registrar-visita")
    public ResponseEntity<Visita> registrarVisita(@RequestBody @Valid RequestVisitaDto payload) {
        return ResponseEntity.status(201).body(accesoService.registrarVisita(payload));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/listar-visitas")
    public ResponseEntity<List<Visita>> listarVisitas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.status(200).body(accesoService.listarVisitasDelDia(fecha));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/visitas-curp/{curp}")
    public ResponseEntity<List<Visita>> listarVisitasCurp(@PathVariable String curp) {
        return ResponseEntity.status(200).body(accesoService.listarVisitasCurp(curp));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/visitas-gratis-disponibles/{id}")
    public ResponseEntity<Map<String, Long>> visitasGratisDisponibles(@PathVariable Long id) {
        return ResponseEntity.status(200).body(Map.of("disponibles", accesoService.visitasGratisDisponibles(id)));
    }
}
