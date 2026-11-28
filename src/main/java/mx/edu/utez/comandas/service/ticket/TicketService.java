package mx.edu.utez.comandas.service.ticket;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.asignacion.Asignacion;
import mx.edu.utez.comandas.model.asignacion.EstadoAsignacion;
import mx.edu.utez.comandas.model.detalle_orden.DetalleOrden;
import mx.edu.utez.comandas.model.detalle_orden.dto.ResponseDetalleOrdenDTO;
import mx.edu.utez.comandas.model.mesa.EstadoMesa;
import mx.edu.utez.comandas.model.mesa.Mesa;
import mx.edu.utez.comandas.model.ticket.FormaPago;
import mx.edu.utez.comandas.model.ticket.Ticket;
import mx.edu.utez.comandas.model.ticket.dto.RequestTerminarMesaDTO;
import mx.edu.utez.comandas.model.ticket.dto.ResponseTicketDTO;
import mx.edu.utez.comandas.repository.asignacion.AsignacionRepository;
import mx.edu.utez.comandas.repository.detalle_orden.DetalleOrdenRepository;
import mx.edu.utez.comandas.repository.mesa.MesaRepository;
import mx.edu.utez.comandas.repository.ticket.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//Terminar una mesa ocupada y generar el ticket (HU-MES-05)
@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final AsignacionRepository asignacionRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final MesaRepository mesaRepository;

    public TicketService(TicketRepository ticketRepository,
                         AsignacionRepository asignacionRepository,
                         DetalleOrdenRepository detalleOrdenRepository,
                         MesaRepository mesaRepository) {
        this.ticketRepository = ticketRepository;
        this.asignacionRepository = asignacionRepository;
        this.detalleOrdenRepository = detalleOrdenRepository;
        this.mesaRepository = mesaRepository;
    }

    private ResponseDetalleOrdenDTO convertirDetalle(DetalleOrden detalle) {
        return new ResponseDetalleOrdenDTO(
                detalle.getId(),
                detalle.getPlatillo().getId(),
                detalle.getPlatillo().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getNotas()
        );
    }

    private ResponseTicketDTO convertir(Ticket ticket, List<DetalleOrden> consumo) {
        return new ResponseTicketDTO(
                ticket.getId(),
                ticket.getAsignacion().getId(),
                ticket.getAsignacion().getMesa().getIdentificador(),
                ticket.getAsignacion().getNumComensales(),
                ticket.getFechaHora(),
                ticket.getTotal(),
                ticket.getFormaPago(),
                consumo.stream().map(this::convertirDetalle).toList()
        );
    }

    @Transactional
    public ResponseTicketDTO terminarMesa(Long idAsignacion, RequestTerminarMesaDTO payload) {
        Asignacion asignacion = asignacionRepository.findById(idAsignacion)
                .orElseThrow(() -> new CustomNotFoundException("La asignacion con id " + idAsignacion + " no existe"));

        if (asignacion.getEstado() != EstadoAsignacion.ACTIVA) {
            throw new CustomBadRequestException("La mesa ya fue terminada");
        }

        //Total = suma de cantidad x precio de todo lo pedido en la asignacion
        List<DetalleOrden> consumo = detalleOrdenRepository.findByOrdenAsignacionId(idAsignacion);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleOrden detalle : consumo) {
            total = total.add(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())));
        }

        //Se termina la asignacion y la mesa queda libre
        asignacion.setHoraFin(LocalDateTime.now());
        asignacion.setEstado(EstadoAsignacion.TERMINADA);
        asignacionRepository.save(asignacion);

        Mesa mesa = asignacion.getMesa();
        mesa.setEstado(EstadoMesa.LIBRE);
        mesaRepository.save(mesa);

        Ticket nuevoTicket = new Ticket();
        nuevoTicket.setAsignacion(asignacion);
        nuevoTicket.setFechaHora(LocalDateTime.now());
        nuevoTicket.setTotal(total);
        if (payload != null && payload.getFormaPago() != null) {
            nuevoTicket.setFormaPago(FormaPago.valueOf(payload.getFormaPago()));
        }
        nuevoTicket = ticketRepository.save(nuevoTicket);
        return convertir(nuevoTicket, consumo);
    }
}
