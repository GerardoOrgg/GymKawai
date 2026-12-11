package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCrearContratoDto {

    @NotNull(message = "El cliente es obligatorio")
    private Long idCliente;

    @NotNull(message = "El plan es obligatorio")
    private Long idPlan;

    private Long idPromocion;

    private LocalDate fechaInicio;
}
