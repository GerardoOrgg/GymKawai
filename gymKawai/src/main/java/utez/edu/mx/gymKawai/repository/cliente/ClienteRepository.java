package utez.edu.mx.gymKawai.repository.cliente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import utez.edu.mx.gymKawai.model.cliente.Cliente;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCurp(String curp);

    boolean existsByCurp(String curp);

    boolean existsByCurpAndIdNot(String curp, Long id);

    List<Cliente> findByEstado(String estado);
}
