package utez.edu.mx.gymKawai.repository.pago;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.pago.Pago;

import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByContratoId(Long idContrato);

    boolean existsByContratoIdAndMesCubierto(Long idContrato, String mesCubierto);
}
