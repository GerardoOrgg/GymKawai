package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestInscripcionDto {

    @NotNull(message = "La clase es obligatoria")
    private Long idClase;

    @NotNull(message = "El cliente es obligatorio")
    private Long idCliente;
}
