package utez.edu.mx.gymKawai.model.clase;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import utez.edu.mx.gymKawai.model.instructor.Instructor;

import java.time.LocalTime;

@Entity
@Table(name = "clase")
@Getter
@Setter
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_clase")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_instructor", nullable = false)
    private Instructor instructor;

    @Column(name = "dias", nullable = false, length = 100)
    private String dias;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "sala", nullable = false, length = 50)
    private String sala;

    @Column(name = "cupo", nullable = false)
    private Integer cupo;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Transient
    private long cupoUsado;
}
