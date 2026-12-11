package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.Email;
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
public class RequestUsuarioDto {

    @NotBlank(message = "El rol no debe estar vacio")
    @Pattern(regexp = "ADMINISTRADOR|RECEPCION|INSTRUCTOR", message = "El rol debe ser ADMINISTRADOR, RECEPCION o INSTRUCTOR")
    private String rol;

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotBlank(message = "El apellido no debe estar vacio")
    private String apellido;

    @NotBlank(message = "El correo no debe estar vacio")
    @Email(message = "El correo no es valido")
    private String email;

    private String password;
}
