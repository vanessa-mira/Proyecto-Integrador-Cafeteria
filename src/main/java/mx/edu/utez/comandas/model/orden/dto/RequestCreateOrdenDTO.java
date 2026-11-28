package mx.edu.utez.comandas.model.orden.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.detalle_orden.dto.RequestDetalleOrdenDTO;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestCreateOrdenDTO {
    @NotNull(message = "La asignacion (mesa ocupada) es obligatoria")
    private Long idAsignacion;

    @NotNull(message = "El usuario (mesero) es obligatorio")
    private Long idUsuario;

    @Valid
    @NotEmpty(message = "La orden debe tener al menos un platillo")
    private List<RequestDetalleOrdenDTO> detalles;
}
