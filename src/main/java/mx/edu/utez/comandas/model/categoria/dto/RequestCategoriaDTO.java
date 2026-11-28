package mx.edu.utez.comandas.model.categoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestCategoriaDTO {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "El nombre no debe pasar de 60 caracteres")
    private String nombre;

    @Size(max = 200, message = "La descripcion no debe pasar de 200 caracteres")
    private String descripcion;
}
