package utez.edu.mx.gymKawai.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.RequestLoginDto;
import utez.edu.mx.gymKawai.controller.dto.RequestUsuarioDto;
import utez.edu.mx.gymKawai.controller.dto.ResponseLoginDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.repository.usuario.UsuarioRepository;
import utez.edu.mx.gymKawai.security.SesionService;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final SesionService sesionService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          SesionService sesionService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.sesionService = sesionService;
    }

    public Usuario crearUsuario(RequestUsuarioDto payload) {
        if (usuarioRepository.existsByEmail(payload.getEmail())) {
            throw new BusinessException("El correo ya esta registrado");
        }
        if (payload.getPassword() == null || payload.getPassword().isBlank()) {
            throw new BusinessException("La contraseña no debe estar vacia");
        }
        Usuario usuario = new Usuario();
        usuario.setRol(payload.getRol());
        usuario.setNombre(payload.getNombre());
        usuario.setApellido(payload.getApellido());
        usuario.setEmail(payload.getEmail());
        usuario.setPassword(passwordEncoder.encode(payload.getPassword()));
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario consultarUsuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new NotFoundException("El usuario no existe"));
    }

    public Usuario actualizarUsuario(Long idUsuario, RequestUsuarioDto payload) {
        Usuario usuario = consultarUsuario(idUsuario);
        if (usuarioRepository.existsByEmailAndIdNot(payload.getEmail(), idUsuario)) {
            throw new BusinessException("El correo ya pertenece a otro usuario");
        }
        usuario.setRol(payload.getRol());
        usuario.setNombre(payload.getNombre());
        usuario.setApellido(payload.getApellido());
        usuario.setEmail(payload.getEmail());
        if (payload.getPassword() != null && !payload.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(payload.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario cambiarEstadoUsuario(Long idUsuario) {
        Usuario usuario = consultarUsuario(idUsuario);
        usuario.setActivo(!usuario.isActivo());
        return usuarioRepository.save(usuario);
    }

    public ResponseLoginDto login(RequestLoginDto payload) {
        Usuario usuario = usuarioRepository.findByEmail(payload.getEmail())
                .orElseThrow(() -> new BusinessException("Correo o contraseña incorrectos"));
        if (!passwordEncoder.matches(payload.getPassword(), usuario.getPassword())) {
            throw new BusinessException("Correo o contraseña incorrectos");
        }
        if (!usuario.isActivo()) {
            throw new BusinessException("El usuario esta desactivado");
        }
        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            throw new BusinessException("El usuario no tiene rol asignado");
        }
        return new ResponseLoginDto(sesionService.crearSesion(usuario), usuario);
    }

    public void logout(String token) {
        sesionService.cerrarSesion(token);
    }
}
