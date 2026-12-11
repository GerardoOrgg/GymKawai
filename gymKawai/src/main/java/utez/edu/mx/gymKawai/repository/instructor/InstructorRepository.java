package utez.edu.mx.gymKawai.repository.instructor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.instructor.Instructor;

import java.util.Optional;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    Optional<Instructor> findByUsuarioId(Long idUsuario);

    boolean existsByUsuarioId(Long idUsuario);

    boolean existsByUsuarioIdAndIdNot(Long idUsuario, Long id);
}
