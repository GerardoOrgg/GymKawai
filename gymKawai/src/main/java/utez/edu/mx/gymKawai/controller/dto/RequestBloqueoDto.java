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
public class RequestBloqueoDto {

    @NotNull(message = "Indica si se bloquea o desbloquea")
    private Boolean bloquear;

    private String motivo;
}
