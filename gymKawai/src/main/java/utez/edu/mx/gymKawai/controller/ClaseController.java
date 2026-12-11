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
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.security.AuthInterceptor;
import utez.edu.mx.gymKawai.security.Roles;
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

    @Roles(Roles.ADMINISTRADOR)
    @PostMapping("/crear-instructor")
    public ResponseEntity<Instructor> crearInstructor(@RequestBody @Valid RequestInstructorDto payload) {
        return ResponseEntity.status(201).body(instructorService.crearInstructor(payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @GetMapping("/listar-instructores")
    public ResponseEntity<List<Instructor>> listarInstructores() {
        return ResponseEntity.status(200).body(instructorService.listarInstructores());
    }

    @Roles(Roles.ADMINISTRADOR)
    @GetMapping("/consultar-instructor/{id}")
    public ResponseEntity<Instructor> consultarInstructor(@PathVariable Long id) {
        return ResponseEntity.status(200).body(instructorService.consultarInstructor(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PutMapping("/actualizar-instructor/{id}")
    public ResponseEntity<Instructor> actualizarInstructor(@PathVariable Long id, @RequestBody @Valid RequestInstructorDto payload) {
        return ResponseEntity.status(200).body(instructorService.actualizarInstructor(id, payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PatchMapping("/cambiar-estado-instructor/{id}")
    public ResponseEntity<Instructor> cambiarEstadoInstructor(@PathVariable Long id) {
        return ResponseEntity.status(200).body(instructorService.cambiarEstadoInstructor(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PostMapping("/crear-clase")
    public ResponseEntity<Clase> crearClase(@RequestBody @Valid RequestClaseDto payload) {
        return ResponseEntity.status(201).body(claseService.crearClase(payload));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-clases")
    public ResponseEntity<List<Clase>> listarClases() {
        return ResponseEntity.status(200).body(claseService.listarClases());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/listar-clases-activas")
    public ResponseEntity<List<Clase>> listarClasesActivas() {
        return ResponseEntity.status(200).body(claseService.listarClasesActivas());
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @GetMapping("/consultar-clase/{id}")
    public ResponseEntity<Clase> consultarClase(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.consultarClase(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PutMapping("/actualizar-clase/{id}")
    public ResponseEntity<Clase> actualizarClase(@PathVariable Long id, @RequestBody @Valid RequestClaseDto payload) {
        return ResponseEntity.status(200).body(claseService.actualizarClase(id, payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PatchMapping("/cambiar-estado-clase/{id}")
    public ResponseEntity<Clase> cambiarEstadoClase(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.cambiarEstadoClase(id));
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/inscribir-cliente")
    public ResponseEntity<Inscripcion> inscribir(@RequestBody @Valid RequestInscripcionDto payload) {
        return ResponseEntity.status(201).body(claseService.inscribir(payload));
    }

    @Roles(Roles.RECEPCION)
    @PatchMapping("/cancelar-inscripcion/{id}")
    public ResponseEntity<Inscripcion> cancelarInscripcion(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.cancelarInscripcion(id));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION, Roles.INSTRUCTOR})
    @GetMapping("/inscritos-clase/{id}")
    public ResponseEntity<List<Inscripcion>> inscritosClase(@PathVariable Long id,
                                                            @RequestAttribute(AuthInterceptor.USUARIO) Usuario usuario) {
        return ResponseEntity.status(200).body(claseService.inscritosClase(id, usuario));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/inscripciones-cliente/{id}")
    public ResponseEntity<List<Inscripcion>> inscripcionesCliente(@PathVariable Long id) {
        return ResponseEntity.status(200).body(claseService.inscripcionesCliente(id));
    }

    @Roles(Roles.INSTRUCTOR)
    @GetMapping("/mis-clases")
    public ResponseEntity<List<Clase>> clasesInstructor(@RequestAttribute(AuthInterceptor.USUARIO) Usuario usuario) {
        return ResponseEntity.status(200).body(claseService.clasesInstructor(usuario.getId()));
    }

    @Roles(Roles.INSTRUCTOR)
    @GetMapping("/mis-inscritos")
    public ResponseEntity<List<Inscripcion>> inscritosInstructor(@RequestAttribute(AuthInterceptor.USUARIO) Usuario usuario) {
        return ResponseEntity.status(200).body(claseService.inscritosInstructor(usuario.getId()));
    }
}
