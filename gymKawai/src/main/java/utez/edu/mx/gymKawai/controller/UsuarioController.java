package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestLoginDto;
import utez.edu.mx.gymKawai.controller.dto.RequestUsuarioDto;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody @Valid RequestLoginDto payload) {
        return ResponseEntity.status(200).body(usuarioService.login(payload));
    }

    @PostMapping("/crear-usuario")
    public ResponseEntity<Usuario> crearUsuario(@RequestBody @Valid RequestUsuarioDto payload) {
        return ResponseEntity.status(201).body(usuarioService.crearUsuario(payload));
    }

    @GetMapping("/listar-usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.status(200).body(usuarioService.listarUsuarios());
    }

    @GetMapping("/consultar-usuario/{id}")
    public ResponseEntity<Usuario> consultarUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.consultarUsuario(id));
    }

    @PutMapping("/actualizar-usuario/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Long id, @RequestBody @Valid RequestUsuarioDto payload) {
        return ResponseEntity.status(200).body(usuarioService.actualizarUsuario(id, payload));
    }

    @PatchMapping("/cambiar-estado-usuario/{id}")
    public ResponseEntity<Usuario> cambiarEstadoUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.cambiarEstadoUsuario(id));
    }
}
