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
public class RequestInstructorDto {

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotBlank(message = "El apellido no debe estar vacio")
    private String apellido;

    @NotBlank(message = "La especialidad no debe estar vacia")
    private String especialidad;

    private String telefono;

    private Long idUsuario;
}
