package utez.edu.mx.gymKawai.security;

import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.exception.UnauthorizedException;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.repository.usuario.UsuarioRepository;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SesionService {

    private final Map<String, Long> sesiones = new ConcurrentHashMap<>();
    private final UsuarioRepository usuarioRepository;

    public SesionService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public String crearSesion(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        sesiones.put(token, usuario.getId());
        return token;
    }

    public Usuario validar(String token) {
        Long idUsuario = sesiones.get(token);
        if (idUsuario == null) {
            throw new UnauthorizedException("La sesion no es valida, inicia sesion de nuevo");
        }
        Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
        if (usuario == null || !usuario.isActivo()) {
            sesiones.remove(token);
            throw new UnauthorizedException("El usuario ya no esta activo");
        }
        return usuario;
    }

    public void cerrarSesion(String token) {
        sesiones.remove(token);
    }
}
