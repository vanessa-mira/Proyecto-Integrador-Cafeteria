package mx.edu.utez.comandas.model.usuario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.comandas.model.rol.Rol;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseUsuarioDTO {
    private Long id;
    private String nombre;
    private String correo;
    private boolean activo;
    private Rol rol;
}
