package mx.edu.utez.comandas.model.asignacion.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.asignacion.EstadoAsignacion;
import mx.edu.utez.comandas.model.asignacion.TipoOrigen;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseAsignacionDTO {
    private Long id;
    private Long idMesa;
    private Long idUsuario;
    private Long idReservacion; //null si fue asignacion al momento
    private TipoOrigen tipoOrigen;
    private int numComensales;
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private EstadoAsignacion estado;
}
