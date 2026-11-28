package mx.edu.utez.comandas.model.mesa.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class RequestMesaDTO {
    @NotBlank(message = "El identificador es obligatorio")
    @Size(max = 20, message = "El identificador no debe pasar de 20 caracteres")
    private String identificador;

    @NotNull(message = "El maximo de comensales es obligatorio")
    @Min(value = 1, message = "El maximo de comensales debe ser al menos 1")
    private Integer maxComensales;
}
