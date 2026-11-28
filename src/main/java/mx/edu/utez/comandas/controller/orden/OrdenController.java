package mx.edu.utez.comandas.controller.orden;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.orden.dto.RequestCreateOrdenDTO;
import mx.edu.utez.comandas.model.orden.dto.RequestUpdateEstadoOrdenDTO;
import mx.edu.utez.comandas.model.orden.dto.ResponseOrdenDTO;
import mx.edu.utez.comandas.service.orden.OrdenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orden")
@CrossOrigin({"*"})
public class OrdenController {
    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    //Tomar orden en una mesa ocupada
    @PostMapping
    public ResponseEntity<ResponseOrdenDTO> createOrden(@RequestBody @Valid RequestCreateOrdenDTO payload) {
        return ResponseEntity.status(201).body(ordenService.createOrden(payload));
    }

    //Cocina actualiza el avance de preparacion
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseOrdenDTO> cambiarEstadoPreparacion(
            @PathVariable Long id, @RequestBody @Valid RequestUpdateEstadoOrdenDTO payload) {
        return ResponseEntity.status(200).body(ordenService.cambiarEstadoPreparacion(id, payload));
    }
}
