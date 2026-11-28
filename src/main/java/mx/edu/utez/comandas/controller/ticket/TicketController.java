package mx.edu.utez.comandas.controller.ticket;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.ticket.dto.RequestTerminarMesaDTO;
import mx.edu.utez.comandas.model.ticket.dto.ResponseTicketDTO;
import mx.edu.utez.comandas.service.ticket.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ticket")
@CrossOrigin({"*"})
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    //Terminar la mesa ocupada y generar el ticket (la forma de pago es opcional)
    @PostMapping("/terminar-mesa/{idAsignacion}")
    public ResponseEntity<ResponseTicketDTO> terminarMesa(
            @PathVariable Long idAsignacion,
            @RequestBody(required = false) @Valid RequestTerminarMesaDTO payload) {
        return ResponseEntity.status(201).body(ticketService.terminarMesa(idAsignacion, payload));
    }
}
