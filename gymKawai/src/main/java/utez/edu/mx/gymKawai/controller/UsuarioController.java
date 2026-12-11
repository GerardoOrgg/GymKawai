package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestLoginDto;
import utez.edu.mx.gymKawai.controller.dto.RequestUsuarioDto;
import utez.edu.mx.gymKawai.controller.dto.ResponseLoginDto;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.security.AuthInterceptor;
import utez.edu.mx.gymKawai.security.Roles;
import utez.edu.mx.gymKawai.service.UsuarioService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseLoginDto> login(@RequestBody @Valid RequestLoginDto payload) {
        return ResponseEntity.status(200).body(usuarioService.login(payload));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION, Roles.INSTRUCTOR})
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader("Authorization") String authorization) {
        usuarioService.logout(authorization.replace("Bearer ", "").trim());
        return ResponseEntity.status(200).body(Map.of("mensaje", "Sesion cerrada"));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION, Roles.INSTRUCTOR})
    @GetMapping("/mi-perfil")
    public ResponseEntity<Usuario> miPerfil(@RequestAttribute(AuthInterceptor.USUARIO) Usuario usuario) {
        return ResponseEntity.status(200).body(usuario);
    }

    @Roles(Roles.ADMINISTRADOR)
    @PostMapping("/crear-usuario")
    public ResponseEntity<Usuario> crearUsuario(@RequestBody @Valid RequestUsuarioDto payload) {
        return ResponseEntity.status(201).body(usuarioService.crearUsuario(payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @GetMapping("/listar-usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.status(200).body(usuarioService.listarUsuarios());
    }

    @Roles(Roles.ADMINISTRADOR)
    @GetMapping("/consultar-usuario/{id}")
    public ResponseEntity<Usuario> consultarUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.consultarUsuario(id));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PutMapping("/actualizar-usuario/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Long id, @RequestBody @Valid RequestUsuarioDto payload) {
        return ResponseEntity.status(200).body(usuarioService.actualizarUsuario(id, payload));
    }

    @Roles(Roles.ADMINISTRADOR)
    @PatchMapping("/cambiar-estado-usuario/{id}")
    public ResponseEntity<Usuario> cambiarEstadoUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.cambiarEstadoUsuario(id));
    }
}
