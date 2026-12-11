package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestClaseDto;
import utez.edu.mx.gymKawai.controller.dto.RequestInscripcionDto;
import utez.edu.mx.gymKawai.controller.dto.RequestInstructorDto;
import utez.edu.mx.gymKawai.model.clase.Clase;
import utez.edu.mx.gymKawai.model.inscripcion.Inscripcion;
import utez.edu.mx.gymKawai.model.instructor.Instructor;
import utez.edu.mx.gymKawai.service.ClaseService;
import utez.edu.mx.gymKawai.service.InstructorService;

import java.util.List;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class ClaseController {

    private final InstructorService instructorService;
    private final ClaseService claseService;

    public ClaseController(InstructorService instructorService, ClaseService claseService) {
        this.instructorService = instructorService;
        this.claseService = claseService;
    }

    @PostMapping("/crear-instructor")
    public ResponseEntity<Instructor> crearInstructor(@RequestBody @Valid RequestInstructorDto payload) {
        return ResponseEntity.status(201).body(instructorService.crearInstructor(payload));
    }

    @GetMapping("/listar-instructores")
    public ResponseEntity<List<Instructor>> listarInstructores() {
        return ResponseEntity.status(200).body(instructorService.listarInstructores());
    }

    @GetMapping("/consultar-instructor/{id}")
    public ResponseEntity<Instructor> consultarInstructor(@PathVariable Long id) {
        return ResponseEntity.status(200).body(instructorService.consultarInstructor(id));
    }

    @PutMapping("/actualizar-instructor/{id}")
    public ResponseEntity<Instructor> actualizarInstructor(@PathVariable Long id, @RequestBody @Valid RequestInstructorDto payload) {
        return ResponseEntity.status(200).body(instructorService.actualizarInstructor(id, payload));
    }

    @PatchMapping("/cambiar-estado-instructor/{id}")
    public ResponseEntity<Instructor> cambiarEstadoInstructor(@PathVariable Long id) {
        return ResponseEntity.status(200).body(instructorService.cambiarEstadoInstructor(id));
    }

    @PostMapping("/crear-clase")
    public ResponseEntity<Clase> crearClase(@RequestBody @Valid RequestClaseDto payload) {
        return ResponseEntity.status(201).body(claseService.crearClase(payload));
    }

    @GetMapping("/listar-clases")
    public ResponseEntity<List<Clase>> listarClases() {
        return ResponseEntity.status(200).body(claseService.listarClases());
    }

    @GetMapping("/listar-clases-activas")
    public ResponseEntity<List<Clase>> listarClasesActivas() {
        return ResponseEntity.status(200).body(claseService.listarClasesActivas());
    }

    @GetMapping("/consultar-clase/{id}")
    public ResponseEntity<Clase> consultarClase(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.consultarClase(id));
    }

    @PutMapping("/actualizar-clase/{id}")
    public ResponseEntity<Clase> actualizarClase(@PathVariable Long id, @RequestBody @Valid RequestClaseDto payload) {
        return ResponseEntity.status(200).body(claseService.actualizarClase(id, payload));
    }

    @PatchMapping("/cambiar-estado-clase/{id}")
    public ResponseEntity<Clase> cambiarEstadoClase(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.cambiarEstadoClase(id));
    }

    @PostMapping("/inscribir-cliente")
    public ResponseEntity<Inscripcion> inscribir(@RequestBody @Valid RequestInscripcionDto payload) {
        return ResponseEntity.status(201).body(claseService.inscribir(payload));
    }

    @PatchMapping("/cancelar-inscripcion/{id}")
    public ResponseEntity<Inscripcion> cancelarInscripcion(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.cancelarInscripcion(id));
    }

    @GetMapping("/inscritos-clase/{id}")
    public ResponseEntity<List<Inscripcion>> inscritosClase(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.inscritosClase(id));
    }

    @GetMapping("/inscripciones-cliente/{id}")
    public ResponseEntity<List<Inscripcion>> inscripcionesCliente(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.inscripcionesCliente(id));
    }

    @GetMapping("/mis-clases/{idUsuario}")
    public ResponseEntity<List<Clase>> clasesInstructor(@PathVariable Long idUsuario) {
        return ResponseEntity.status(200).body(claseService.clasesInstructor(idUsuario));
    }

    @GetMapping("/mis-inscritos/{idUsuario}")
    public ResponseEntity<List<Inscripcion>> inscritosInstructor(@PathVariable Long idUsuario) {
        return ResponseEntity.status(200).body(claseService.inscritosInstructor(idUsuario));
    }
}
