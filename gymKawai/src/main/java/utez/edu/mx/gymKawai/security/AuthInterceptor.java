package utez.edu.mx.gymKawai.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import utez.edu.mx.gymKawai.exception.ForbiddenException;
import utez.edu.mx.gymKawai.exception.UnauthorizedException;
import utez.edu.mx.gymKawai.model.usuario.Usuario;

import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USUARIO = "usuarioSesion";

    private final SesionService sesionService;

    public AuthInterceptor(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod metodo)) {
            return true;
        }
        Roles roles = metodo.getMethodAnnotation(Roles.class);
        if (roles == null) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException("Debes iniciar sesion");
        }
        Usuario usuario = sesionService.validar(header.substring(7).trim());
        if (!Arrays.asList(roles.value()).contains(usuario.getRol())) {
            throw new ForbiddenException("Tu rol no tiene permiso para esta accion");
        }
        request.setAttribute(USUARIO, usuario);
        return true;
    }
}
