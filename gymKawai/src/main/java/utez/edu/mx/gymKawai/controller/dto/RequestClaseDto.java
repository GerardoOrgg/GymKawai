package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestClaseDto {

    @NotBlank(message = "El nombre no debe estar vacio")
    private String nombre;

    @NotNull(message = "El instructor es obligatorio")
    private Long idInstructor;

    @NotBlank(message = "Los dias no deben estar vacios")
    private String dias;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @NotBlank(message = "La sala no debe estar vacia")
    private String sala;

    @NotNull(message = "El cupo es obligatorio")
    @Positive(message = "El cupo debe ser mayor a cero")
    private Integer cupo;
}
