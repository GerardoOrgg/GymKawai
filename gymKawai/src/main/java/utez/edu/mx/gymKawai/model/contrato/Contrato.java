package utez.edu.mx.gymKawai.model.contrato;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.plan.PlanMensual;
import utez.edu.mx.gymKawai.model.promocion.Promocion;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contrato")
@Getter
@Setter
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contrato")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_plan", nullable = false)
    private PlanMensual plan;

    @ManyToOne
    @JoinColumn(name = "id_promocion")
    private Promocion promocion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "precio_acordado", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioAcordado;

    @Column(name = "meses_fidelidad", nullable = false)
    private Integer mesesFidelidad;

    @Column(name = "porcentaje_penalizacion", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajePenalizacion;

    @Column(name = "visitas_gratis_mes", nullable = false)
    private Integer visitasGratisMes;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_cancelacion")
    private LocalDate fechaCancelacion;

    @Column(name = "cancelacion_anticipada")
    private Boolean cancelacionAnticipada;

    @Column(name = "monto_penalizacion", precision = 10, scale = 2)
    private BigDecimal montoPenalizacion;
}
