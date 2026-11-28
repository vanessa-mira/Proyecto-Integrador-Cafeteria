package mx.edu.utez.comandas.controller.platillo;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.platillo.Platillo;
import mx.edu.utez.comandas.model.platillo.dto.RequestPlatilloDTO;
import mx.edu.utez.comandas.service.platillo.PlatilloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/platillo")
@CrossOrigin({"*"})
public class PlatilloController {
    private final PlatilloService platilloService;

    public PlatilloController(PlatilloService platilloService) {
        this.platilloService = platilloService;
    }

    @GetMapping
    public ResponseEntity<List<Platillo>> getAllPlatillos() {
        return ResponseEntity.status(200).body(platilloService.getAllPlatillos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Platillo> getPlatilloById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(platilloService.getPlatilloById(id));
    }

    @PostMapping
    public ResponseEntity<Platillo> createPlatillo(@RequestBody @Valid RequestPlatilloDTO payload) {
        return ResponseEntity.status(201).body(platilloService.createPlatillo(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Platillo> updatePlatillo(@PathVariable Long id,
                                                   @RequestBody @Valid RequestPlatilloDTO payload) {
        return ResponseEntity.status(200).body(platilloService.updatePlatillo(id, payload));
    }

    @PatchMapping("/{id}/disponible")
    public ResponseEntity<Platillo> marcarDisponible(@PathVariable Long id) {
        return ResponseEntity.status(200).body(platilloService.cambiarDisponibilidad(id, true));
    }

    @PatchMapping("/{id}/agotado")
    public ResponseEntity<Platillo> marcarAgotado(@PathVariable Long id) {
        return ResponseEntity.status(200).body(platilloService.cambiarDisponibilidad(id, false));
    }
}
