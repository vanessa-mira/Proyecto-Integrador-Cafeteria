package mx.edu.utez.comandas.model.ticket.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestTerminarMesaDTO {
    //Opcional: solo si aplica
    @Pattern(
            regexp = "^(EFECTIVO|TARJETA|TRANSFERENCIA)$",
            message = "La forma de pago debe ser EFECTIVO, TARJETA o TRANSFERENCIA"
    )
    private String formaPago;
}
