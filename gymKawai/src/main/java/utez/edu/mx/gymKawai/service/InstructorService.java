package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.RequestInstructorDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.instructor.Instructor;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.repository.instructor.InstructorRepository;
import utez.edu.mx.gymKawai.repository.usuario.UsuarioRepository;

import java.util.List;

@Service
public class InstructorService {

    private final InstructorRepository instructorRepository;
    private final UsuarioRepository usuarioRepository;

    public InstructorService(InstructorRepository instructorRepository, UsuarioRepository usuarioRepository) {
        this.instructorRepository = instructorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Instructor crearInstructor(RequestInstructorDto payload) {
        Instructor instructor = new Instructor();
        llenarInstructor(instructor, payload, null);
        instructor.setActivo(true);
        return instructorRepository.save(instructor);
    }

    public List<Instructor> listarInstructores() {
        return instructorRepository.findAll();
    }

    public Instructor consultarInstructor(Long idInstructor) {
        return instructorRepository.findById(idInstructor)
                .orElseThrow(() -> new NotFoundException("El instructor no existe"));
    }

    public Instructor actualizarInstructor(Long idInstructor, RequestInstructorDto payload) {
        Instructor instructor = consultarInstructor(idInstructor);
        llenarInstructor(instructor, payload, idInstructor);
        return instructorRepository.save(instructor);
    }

    public Instructor cambiarEstadoInstructor(Long idInstructor) {
        Instructor instructor = consultarInstructor(idInstructor);
        instructor.setActivo(!instructor.isActivo());
        return instructorRepository.save(instructor);
    }

    private void llenarInstructor(Instructor instructor, RequestInstructorDto payload, Long idInstructor) {
        Usuario usuario = null;
        if (payload.getIdUsuario() != null) {
            usuario = usuarioRepository.findById(payload.getIdUsuario())
                    .orElseThrow(() -> new NotFoundException("El usuario no existe"));
            if (!usuario.getRol().equals("INSTRUCTOR")) {
                throw new BusinessException("El usuario no tiene rol de instructor");
            }
            boolean ocupado = idInstructor == null
                    ? instructorRepository.existsByUsuarioId(usuario.getId())
                    : instructorRepository.existsByUsuarioIdAndIdNot(usuario.getId(), idInstructor);
            if (ocupado) {
                throw new BusinessException("Ese usuario ya esta ligado a otro instructor");
            }
        }
        instructor.setNombre(payload.getNombre());
        instructor.setApellido(payload.getApellido());
        instructor.setEspecialidad(payload.getEspecialidad());
        instructor.setTelefono(payload.getTelefono());
        instructor.setUsuario(usuario);
    }
}
