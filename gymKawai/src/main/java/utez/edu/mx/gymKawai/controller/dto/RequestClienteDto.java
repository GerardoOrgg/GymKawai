package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestClienteDto {

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotBlank(message = "El apellido no debe estar vacio")
    private String apellido;

    @NotBlank(message = "La CURP no debe estar vacia")
    @Pattern(regexp = "(?i)^[A-Z]{4}\\d{6}[HMX][A-Z]{5}[A-Z0-9]\\d$", message = "La CURP no es valida")
    private String curp;

    @NotBlank(message = "El telefono no debe estar vacio")
    @Pattern(regexp = "^\\d{10}$", message = "El telefono debe tener 10 digitos")
    private String telefono;

    private String email;
}
