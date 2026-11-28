package mx.edu.utez.comandas.model.detalle_orden.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDetalleOrdenDTO {
    private Long id;
    private Long idPlatillo;
    private String nombrePlatillo;
    private int cantidad;
    private BigDecimal precioUnitario;
    private String notas;
}
