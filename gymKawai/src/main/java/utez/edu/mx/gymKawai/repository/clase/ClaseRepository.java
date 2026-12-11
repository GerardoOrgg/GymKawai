package utez.edu.mx.gymKawai.repository.clase;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.clase.Clase;

import java.util.List;

@Repository
public interface ClaseRepository extends JpaRepository<Clase, Long> {

    List<Clase> findByActivoTrue();

    List<Clase> findByInstructorId(Long idInstructor);
}
