package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.gymKawai.controller.dto.RequestClaseDto;
import utez.edu.mx.gymKawai.controller.dto.RequestInscripcionDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.ForbiddenException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.clase.Clase;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.inscripcion.Inscripcion;
import utez.edu.mx.gymKawai.model.instructor.Instructor;
import utez.edu.mx.gymKawai.model.usuario.Usuario;
import utez.edu.mx.gymKawai.repository.clase.ClaseRepository;
import utez.edu.mx.gymKawai.repository.cliente.ClienteRepository;
import utez.edu.mx.gymKawai.repository.inscripcion.InscripcionRepository;
import utez.edu.mx.gymKawai.repository.instructor.InstructorRepository;
import utez.edu.mx.gymKawai.security.Roles;

import java.time.LocalDate;
import java.util.List;

@Service
public class ClaseService {

    public static final String INSCRIPCION_VIGENTE = "VIGENTE";
    public static final String INSCRIPCION_CANCELADA = "CANCELADA";

    private final ClaseRepository claseRepository;
    private final InstructorRepository instructorRepository;
    private final InscripcionRepository inscripcionRepository;
    private final ClienteRepository clienteRepository;
    private final EstadoPagoService estadoPagoService;

    public ClaseService(ClaseRepository claseRepository, InstructorRepository instructorRepository,
                        InscripcionRepository inscripcionRepository, ClienteRepository clienteRepository,
                        EstadoPagoService estadoPagoService) {
        this.claseRepository = claseRepository;
        this.instructorRepository = instructorRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.clienteRepository = clienteRepository;
        this.estadoPagoService = estadoPagoService;
    }

    public Clase crearClase(RequestClaseDto payload) {
        Clase clase = new Clase();
        llenarClase(clase, payload);
        clase.setActivo(true);
        return conCupo(claseRepository.save(clase));
    }

    public List<Clase> listarClases() {
        return claseRepository.findAll().stream().map(this::conCupo).toList();
    }

    public List<Clase> listarClasesActivas() {
        return claseRepository.findByActivoTrue().stream().map(this::conCupo).toList();
    }

    public Clase consultarClase(Long idClase) {
        return conCupo(buscarClase(idClase));
    }

    public Clase actualizarClase(Long idClase, RequestClaseDto payload) {
        Clase clase = buscarClase(idClase);
        long inscritos = inscripcionRepository.countByClaseIdAndEstado(idClase, INSCRIPCION_VIGENTE);
        if (payload.getCupo() < inscritos) {
            throw new BusinessException("El cupo no puede ser menor a los " + inscritos + " inscritos actuales");
        }
        llenarClase(clase, payload);
        return conCupo(claseRepository.save(clase));
    }

    public Clase cambiarEstadoClase(Long idClase) {
        Clase clase = buscarClase(idClase);
        clase.setActivo(!clase.isActivo());
        return conCupo(claseRepository.save(clase));
    }

    @Transactional
    public Inscripcion inscribir(RequestInscripcionDto payload) {
        Clase clase = buscarClase(payload.getIdClase());
        Cliente cliente = clienteRepository.findById(payload.getIdCliente())
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));
        cliente = estadoPagoService.actualizarCliente(cliente);

        if (!clase.isActivo()) {
            throw new BusinessException("La clase no esta activa");
        }
        if (cliente.getEstado().equals(EstadoPagoService.CLIENTE_BLOQUEADO)) {
            throw new BusinessException("El cliente esta bloqueado");
        }
        if (inscripcionRepository.existsByClaseIdAndClienteIdAndEstado(clase.getId(), cliente.getId(), INSCRIPCION_VIGENTE)) {
            throw new BusinessException("El cliente ya esta inscrito en esta clase");
        }
        if (inscripcionRepository.countByClaseIdAndEstado(clase.getId(), INSCRIPCION_VIGENTE) >= clase.getCupo()) {
            throw new BusinessException("La clase ya no tiene cupo");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setClase(clase);
        inscripcion.setCliente(cliente);
        inscripcion.setFechaInscripcion(LocalDate.now());
        inscripcion.setEstado(INSCRIPCION_VIGENTE);
        inscripcion = inscripcionRepository.save(inscripcion);
        conCupo(clase);
        return inscripcion;
    }

    public Inscripcion cancelarInscripcion(Long idInscripcion) {
        Inscripcion inscripcion = inscripcionRepository.findById(idInscripcion)
                .orElseThrow(() -> new NotFoundException("La inscripcion no existe"));
        if (inscripcion.getEstado().equals(INSCRIPCION_CANCELADA)) {
            throw new BusinessException("La inscripcion ya esta cancelada");
        }
        inscripcion.setEstado(INSCRIPCION_CANCELADA);
        return inscripcionRepository.save(inscripcion);
    }

    public List<Inscripcion> inscritosClase(Long idClase, Usuario usuario) {
        Clase clase = buscarClase(idClase);
        if (usuario.getRol().equals(Roles.INSTRUCTOR)) {
            Instructor instructor = instructorPorUsuario(usuario.getId());
            if (!clase.getInstructor().getId().equals(instructor.getId())) {
                throw new ForbiddenException("Solo puedes ver los inscritos de tus clases");
            }
        }
        return inscripcionRepository.findByClaseIdAndEstado(idClase, INSCRIPCION_VIGENTE);
    }

    public List<Inscripcion> inscripcionesCliente(Long idCliente) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new NotFoundException("El cliente no existe");
        }
        return inscripcionRepository.findByClienteIdAndEstado(idCliente, INSCRIPCION_VIGENTE);
    }

    public List<Clase> clasesInstructor(Long idUsuario) {
        Instructor instructor = instructorPorUsuario(idUsuario);
        return claseRepository.findByInstructorId(instructor.getId()).stream().map(this::conCupo).toList();
    }

    public List<Inscripcion> inscritosInstructor(Long idUsuario) {
        Instructor instructor = instructorPorUsuario(idUsuario);
        return inscripcionRepository.findByClaseInstructorIdAndEstado(instructor.getId(), INSCRIPCION_VIGENTE);
    }

    private Instructor instructorPorUsuario(Long idUsuario) {
        return instructorRepository.findByUsuarioId(idUsuario)
                .orElseThrow(() -> new NotFoundException("No hay un instructor ligado a ese usuario"));
    }

    private Clase buscarClase(Long idClase) {
        return claseRepository.findById(idClase)
                .orElseThrow(() -> new NotFoundException("La clase no existe"));
    }

    private Clase conCupo(Clase clase) {
        clase.setCupoUsado(inscripcionRepository.countByClaseIdAndEstado(clase.getId(), INSCRIPCION_VIGENTE));
        return clase;
    }

    private void llenarClase(Clase clase, RequestClaseDto payload) {
        if (!payload.getHoraFin().isAfter(payload.getHoraInicio())) {
            throw new BusinessException("La hora de fin debe ser despues de la hora de inicio");
        }
        Instructor instructor = instructorRepository.findById(payload.getIdInstructor())
                .orElseThrow(() -> new NotFoundException("El instructor no existe"));
        boolean cambiaInstructor = clase.getInstructor() == null || !clase.getInstructor().getId().equals(instructor.getId());
        if (cambiaInstructor && !instructor.isActivo()) {
            throw new BusinessException("El instructor esta inactivo, no se le pueden asignar clases");
        }
        clase.setNombre(payload.getNombre());
        clase.setInstructor(instructor);
        clase.setDias(payload.getDias());
        clase.setHoraInicio(payload.getHoraInicio());
        clase.setHoraFin(payload.getHoraFin());
        clase.setSala(payload.getSala());
        clase.setCupo(payload.getCupo());
    }
}
