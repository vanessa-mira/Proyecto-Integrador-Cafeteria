package mx.edu.utez.comandas.model.orden.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestUpdateEstadoOrdenDTO {
    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
            regexp = "^(RECIBIDA|PREPARANDO|LISTA|ENTREGADA)$",
            message = "El estado debe ser RECIBIDA, PREPARANDO, LISTA o ENTREGADA"
    )
    private String estado;
}
