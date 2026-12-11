package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestVisitaDto {

    @NotBlank(message = "La CURP no debe estar vacia")
    @Pattern(regexp = "(?i)^[A-Z]{4}\\d{6}[HMX][A-Z]{5}[A-Z0-9]\\d$", message = "La CURP no es valida")
    private String curp;

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotBlank(message = "El tipo no debe estar vacio")
    @Pattern(regexp = "SUELTA|GRATIS", message = "El tipo debe ser SUELTA o GRATIS")
    private String tipo;

    private String curpTitular;

    @Positive(message = "El monto debe ser mayor a cero")
    private BigDecimal monto;
}
