package mx.edu.utez.comandas.model.reservacion.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RequestCreateReservacionDTO {
    @NotNull(message = "La mesa es obligatoria")
    private Long idMesa;

    @NotNull(message = "El usuario que registra la reservacion es obligatorio")
    private Long idUsuario;

    @NotBlank(message = "El nombre de contacto es obligatorio")
    @Size(max = 100, message = "El nombre de contacto no debe pasar de 100 caracteres")
    private String nombreContacto;

    @NotBlank(message = "El telefono de contacto es obligatorio")
    @Size(max = 20, message = "El telefono de contacto no debe pasar de 20 caracteres")
    private String telefonoContacto;

    //Formato en que vamos a recibir la fecha y hora
    @NotNull(message = "La fecha y hora de inicio es obligatoria")
    @Future(message = "La fecha y hora de la reservacion debe ser futura")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fechaHoraInicio;

    @NotNull(message = "El numero de comensales es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 comensal")
    private Integer numComensales;
}
