package utez.edu.mx.gymKawai.repository.visita;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.visita.Visita;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VisitaRepository extends JpaRepository<Visita, Long> {

    List<Visita> findByCurpOrderByFechaHoraDesc(String curp);

    List<Visita> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime desde, LocalDateTime hasta);

    long countByContratoIdAndTipoAndFechaHoraBetween(Long idContrato, String tipo, LocalDateTime desde, LocalDateTime hasta);
}
