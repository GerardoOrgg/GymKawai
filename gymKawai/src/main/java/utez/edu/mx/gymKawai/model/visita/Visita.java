package utez.edu.mx.gymKawai.model.visita;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import utez.edu.mx.gymKawai.model.contrato.Contrato;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "visita")
@Getter
@Setter
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_visita")
    private Long id;

    @Column(name = "curp", nullable = false, length = 18)
    private String curp;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 10)
    private String tipo;

    @ManyToOne
    @JoinColumn(name = "id_contrato")
    private Contrato contrato;

    @Column(name = "monto", precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
}
