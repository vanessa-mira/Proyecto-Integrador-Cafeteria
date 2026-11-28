package mx.edu.utez.comandas.model.asignacion.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestCreateAsignacionDTO {
    @NotNull(message = "La mesa es obligatoria")
    private Long idMesa;

    @NotNull(message = "El usuario (mesero) es obligatorio")
    private Long idUsuario;

    @NotNull(message = "El numero de comensales es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 comensal")
    private Integer numComensales;
}
