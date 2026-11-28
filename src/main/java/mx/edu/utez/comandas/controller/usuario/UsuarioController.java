package mx.edu.utez.comandas.controller.usuario;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.usuario.dto.RequestCreateUsuarioDTO;
import mx.edu.utez.comandas.model.usuario.dto.RequestUpdateUsuarioDTO;
import mx.edu.utez.comandas.model.usuario.dto.ResponseUsuarioDTO;
import mx.edu.utez.comandas.service.usuario.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuario")
@CrossOrigin({"*"})
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<ResponseUsuarioDTO>> getAllUsers() {
        return ResponseEntity.status(200).body(usuarioService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<ResponseUsuarioDTO> createUser(@RequestBody @Valid RequestCreateUsuarioDTO payload) {
        return ResponseEntity.status(201).body(usuarioService.createUser(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDTO> updateUser(@PathVariable Long id,
                                                         @RequestBody @Valid RequestUpdateUsuarioDTO payload) {
        return ResponseEntity.status(200).body(usuarioService.updateUser(id, payload));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ResponseUsuarioDTO> activarUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.cambiarEstado(id, true));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ResponseUsuarioDTO> desactivarUsuario(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.cambiarEstado(id, false));
    }
}
