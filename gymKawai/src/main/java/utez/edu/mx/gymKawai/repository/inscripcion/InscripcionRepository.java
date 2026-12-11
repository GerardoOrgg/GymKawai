package utez.edu.mx.gymKawai.repository.inscripcion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.inscripcion.Inscripcion;

import java.util.List;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    long countByClaseIdAndEstado(Long idClase, String estado);

    boolean existsByClaseIdAndClienteIdAndEstado(Long idClase, Long idCliente, String estado);

    List<Inscripcion> findByClaseIdAndEstado(Long idClase, String estado);

    List<Inscripcion> findByClaseInstructorIdAndEstado(Long idInstructor, String estado);

    List<Inscripcion> findByClienteIdAndEstado(Long idCliente, String estado);
}
