package mx.edu.utez.comandas.model.detalle_orden.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestDetalleOrdenDTO {
    @NotNull(message = "El platillo es obligatorio")
    private Long idPlatillo;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    @Size(max = 255, message = "Las notas no deben pasar de 255 caracteres")
    private String notas; //por ejemplo "sin cebolla"
}
