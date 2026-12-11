package utez.edu.mx.gymKawai.model.inscripcion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import utez.edu.mx.gymKawai.model.clase.Clase;
import utez.edu.mx.gymKawai.model.cliente.Cliente;

import java.time.LocalDate;

@Entity
@Table(name = "inscripcion")
@Getter
@Setter
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inscripcion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_clase", nullable = false)
    private Clase clase;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDate fechaInscripcion;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}
