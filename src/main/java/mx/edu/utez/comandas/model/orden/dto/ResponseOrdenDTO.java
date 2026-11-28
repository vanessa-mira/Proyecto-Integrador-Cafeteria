package mx.edu.utez.comandas.model.orden.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.detalle_orden.dto.ResponseDetalleOrdenDTO;
import mx.edu.utez.comandas.model.orden.EstadoPreparacion;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseOrdenDTO {
    private Long id;
    private Long idAsignacion;
    private Long idMesa;
    private Long idUsuario;
    private LocalDateTime fechaHora;
    private EstadoPreparacion estadoPreparacion;
    private List<ResponseDetalleOrdenDTO> detalles;
}
