package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestEntradaDto {

    @NotBlank(message = "La CURP no debe estar vacia")
    private String curp;
}
