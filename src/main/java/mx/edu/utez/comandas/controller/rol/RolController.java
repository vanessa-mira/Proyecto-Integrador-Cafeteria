package mx.edu.utez.comandas.controller.rol;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.rol.Rol;
import mx.edu.utez.comandas.model.rol.dto.RequestRolDTO;
import mx.edu.utez.comandas.service.rol.RolService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rol")
@CrossOrigin({"*"})
public class RolController {
    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @GetMapping
    public ResponseEntity<List<Rol>> getAllRoles() {
        return ResponseEntity.status(200).body(rolService.getAllRoles());
    }

    @PostMapping
    public ResponseEntity<Rol> createRol(@RequestBody @Valid RequestRolDTO payload) {
        return ResponseEntity.status(201).body(rolService.createRol(payload));
    }
}
