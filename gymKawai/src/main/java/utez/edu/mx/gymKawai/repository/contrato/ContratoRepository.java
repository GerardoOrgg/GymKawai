package utez.edu.mx.gymKawai.repository.contrato;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.contrato.Contrato;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    List<Contrato> findByClienteId(Long idCliente);

    List<Contrato> findByEstadoIn(Collection<String> estados);

    Optional<Contrato> findFirstByClienteIdAndEstadoIn(Long idCliente, Collection<String> estados);
}
