package mx.edu.utez.comandas.model.reservacion.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.reservacion.EstadoReservacion;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseReservacionDTO {
    private Long id;
    private Long idMesa;
    private Long idUsuario;
    private String nombreContacto;
    private String telefonoContacto;
    private LocalDateTime fechaHoraInicio;
    private int numComensales;
    private EstadoReservacion estado;
}
