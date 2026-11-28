package mx.edu.utez.comandas.controller.mesa;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.mesa.Mesa;
import mx.edu.utez.comandas.model.mesa.dto.RequestMesaDTO;
import mx.edu.utez.comandas.service.mesa.MesaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mesa")
@CrossOrigin({"*"})
public class MesaController {
    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @GetMapping
    public ResponseEntity<List<Mesa>> getAllMesas() {
        return ResponseEntity.status(200).body(mesaService.getAllMesas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mesa> getMesaById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(mesaService.getMesaById(id));
    }

    @PostMapping
    public ResponseEntity<Mesa> createMesa(@RequestBody @Valid RequestMesaDTO payload) {
        return ResponseEntity.status(201).body(mesaService.createMesa(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Mesa> updateMesa(@PathVariable Long id, @RequestBody @Valid RequestMesaDTO payload) {
        return ResponseEntity.status(200).body(mesaService.updateMesa(id, payload));
    }
}
