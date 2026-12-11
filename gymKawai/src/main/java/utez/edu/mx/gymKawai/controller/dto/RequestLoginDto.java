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
public class RequestLoginDto {

    @NotBlank(message = "El correo no debe estar vacio")
    private String email;

    @NotBlank(message = "La contraseña no debe estar vacia")
    private String password;
}
