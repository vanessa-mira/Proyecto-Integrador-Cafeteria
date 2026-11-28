package mx.edu.utez.comandas.model.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.detalle_orden.dto.ResponseDetalleOrdenDTO;
import mx.edu.utez.comandas.model.ticket.FormaPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseTicketDTO {
    private Long id;
    private Long idAsignacion;
    private String identificadorMesa;
    private int numComensales;
    private LocalDateTime fechaHora;
    private BigDecimal total;
    private FormaPago formaPago;
    private List<ResponseDetalleOrdenDTO> consumo;
}
