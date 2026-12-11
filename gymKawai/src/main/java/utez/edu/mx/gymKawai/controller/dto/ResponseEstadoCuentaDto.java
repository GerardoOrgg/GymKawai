package utez.edu.mx.gymKawai.controller.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseEstadoCuentaDto {

    private Long idContrato;

    private String estado;

    private List<String> mesesPagados;

    private List<String> mesesVencidos;

    private String mesActual;

    private LocalDate fechaPagoMesActual;

    private LocalDate fechaLimiteMesActual;

    private boolean mesActualPagado;
}
