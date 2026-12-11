package utez.edu.mx.gymKawai.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import utez.edu.mx.gymKawai.model.usuario.Usuario;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseLoginDto {

    private String token;

    private Usuario usuario;
}
