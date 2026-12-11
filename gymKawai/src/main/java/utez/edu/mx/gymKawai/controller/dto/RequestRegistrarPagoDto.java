package utez.edu.mx.gymKawai.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestRegistrarPagoDto {

    @NotNull(message = "El contrato es obligatorio")
    private Long idContrato;

    @NotBlank(message = "El mes no debe estar vacio")
    @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "El mes debe ser como 2026-11")
    private String mesCubierto;

    @NotBlank(message = "La forma de pago no debe estar vacia")
    @Pattern(regexp = "EFECTIVO|TARJETA|TRANSFERENCIA", message = "La forma de pago debe ser EFECTIVO, TARJETA o TRANSFERENCIA")
    private String formaPago;
}
