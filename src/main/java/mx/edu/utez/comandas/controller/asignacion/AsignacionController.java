package mx.edu.utez.comandas.controller.asignacion;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.asignacion.dto.RequestCreateAsignacionDTO;
import mx.edu.utez.comandas.model.asignacion.dto.ResponseAsignacionDTO;
import mx.edu.utez.comandas.service.asignacion.AsignacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/asignacion")
@CrossOrigin({"*"})
public class AsignacionController {
    private final AsignacionService asignacionService;

    public AsignacionController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    //Asignacion de mesa al momento
    @PostMapping
    public ResponseEntity<ResponseAsignacionDTO> createAsignacion(
            @RequestBody @Valid RequestCreateAsignacionDTO payload) {
        return ResponseEntity.status(201).body(asignacionService.createAsignacion(payload));
    }

    //Iniciar una reservacion: la mesa pasa a ocupada
    @PostMapping("/reservacion/{idReservacion}")
    public ResponseEntity<ResponseAsignacionDTO> iniciarReservacion(@PathVariable Long idReservacion) {
        return ResponseEntity.status(201).body(asignacionService.iniciarReservacion(idReservacion));
    }
}
