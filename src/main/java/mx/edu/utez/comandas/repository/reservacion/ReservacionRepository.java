package mx.edu.utez.comandas.repository.reservacion;

import mx.edu.utez.comandas.model.reservacion.EstadoReservacion;
import mx.edu.utez.comandas.model.reservacion.Reservacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservacionRepository extends JpaRepository<Reservacion, Long> {
    //reservaciones de una mesa, con cierto estado, que inician dentro de un rango de fechas
    List<Reservacion> findByMesaIdAndEstadoAndFechaHoraInicioBetween(
            Long idMesa, EstadoReservacion estado, LocalDateTime desde, LocalDateTime hasta);
}
