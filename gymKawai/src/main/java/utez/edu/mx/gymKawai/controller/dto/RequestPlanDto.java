package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestPlanDto {

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    private BigDecimal precioMensual;

    @NotNull(message = "Los meses de fidelidad son obligatorios")
    @PositiveOrZero(message = "Los meses de fidelidad no pueden ser negativos")
    private Integer mesesFidelidad;

    @NotNull(message = "El porcentaje de penalizacion es obligatorio")
    @PositiveOrZero(message = "La penalizacion no puede ser negativa")
    @DecimalMax(value = "100", message = "La penalizacion no puede ser mayor a 100")
    private BigDecimal porcentajePenalizacion;

    @NotNull(message = "Las visitas gratis son obligatorias")
    @PositiveOrZero(message = "Las visitas gratis no pueden ser negativas")
    private Integer visitasGratisMes;
}
