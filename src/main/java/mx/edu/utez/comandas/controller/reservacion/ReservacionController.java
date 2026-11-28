package mx.edu.utez.comandas.controller.reservacion;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.reservacion.dto.RequestCreateReservacionDTO;
import mx.edu.utez.comandas.model.reservacion.dto.ResponseReservacionDTO;
import mx.edu.utez.comandas.service.reservacion.ReservacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservacion")
@CrossOrigin({"*"})
public class ReservacionController {
    private final ReservacionService reservacionService;

    public ReservacionController(ReservacionService reservacionService) {
        this.reservacionService = reservacionService;
    }

    @PostMapping
    public ResponseEntity<ResponseReservacionDTO> createReservacion(
            @RequestBody @Valid RequestCreateReservacionDTO payload) {
        return ResponseEntity.status(201).body(reservacionService.createReservacion(payload));
    }
}
