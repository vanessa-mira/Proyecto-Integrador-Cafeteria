package mx.edu.utez.comandas.service.reservacion;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.mesa.EstadoMesa;
import mx.edu.utez.comandas.model.mesa.Mesa;
import mx.edu.utez.comandas.model.reservacion.EstadoReservacion;
import mx.edu.utez.comandas.model.reservacion.Reservacion;
import mx.edu.utez.comandas.model.reservacion.dto.RequestCreateReservacionDTO;
import mx.edu.utez.comandas.model.reservacion.dto.ResponseReservacionDTO;
import mx.edu.utez.comandas.model.usuario.Usuario;
import mx.edu.utez.comandas.repository.mesa.MesaRepository;
import mx.edu.utez.comandas.repository.reservacion.ReservacionRepository;
import mx.edu.utez.comandas.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

//Servicios de las reservaciones de mesa (HU-MES-02)
@Service
public class ReservacionService {
    private final ReservacionRepository reservacionRepository;
    private final MesaRepository mesaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservacionService(ReservacionRepository reservacionRepository,
                              MesaRepository mesaRepository,
                              UsuarioRepository usuarioRepository) {
        this.reservacionRepository = reservacionRepository;
        this.mesaRepository = mesaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private ResponseReservacionDTO convertir(Reservacion reservacion) {
        return new ResponseReservacionDTO(
                reservacion.getId(),
                reservacion.getMesa().getId(),
                reservacion.getUsuario().getId(),
                reservacion.getNombreContacto(),
                reservacion.getTelefonoContacto(),
                reservacion.getFechaHoraInicio(),
                reservacion.getNumComensales(),
                reservacion.getEstado()
        );
    }

    @Transactional
    public ResponseReservacionDTO createReservacion(RequestCreateReservacionDTO payload) {
        Mesa mesa = mesaRepository.findById(payload.getIdMesa())
                .orElseThrow(() -> new CustomNotFoundException("La mesa con id " + payload.getIdMesa() + " no existe"));
        Usuario usuario = usuarioRepository.findById(payload.getIdUsuario())
                .orElseThrow(() -> new CustomNotFoundException("El usuario con id " + payload.getIdUsuario() + " no existe"));

        if (!usuario.isActivo()) {
            throw new CustomBadRequestException("El usuario no esta activo");
        }
        if (payload.getNumComensales() > mesa.getMaxComensales()) {
            throw new CustomBadRequestException(
                    "El numero de comensales excede el maximo de la mesa (" + mesa.getMaxComensales() + ")");
        }

        //Que no se empalme con otra reservacion pendiente de la misma mesa (una hora antes o despues)
        LocalDateTime inicio = payload.getFechaHoraInicio();
        if (!reservacionRepository.findByMesaIdAndEstadoAndFechaHoraInicioBetween(
                mesa.getId(), EstadoReservacion.PENDIENTE, inicio.minusHours(1), inicio.plusHours(1)).isEmpty()) {
            throw new CustomBadRequestException("La mesa ya tiene otra reservacion a una hora o menos de esa fecha");
        }

        Reservacion nuevaReservacion = new Reservacion();
        nuevaReservacion.setMesa(mesa);
        nuevaReservacion.setUsuario(usuario);
        nuevaReservacion.setNombreContacto(payload.getNombreContacto());
        nuevaReservacion.setTelefonoContacto(payload.getTelefonoContacto());
        nuevaReservacion.setFechaHoraInicio(inicio);
        nuevaReservacion.setNumComensales(payload.getNumComensales());
        nuevaReservacion.setEstado(EstadoReservacion.PENDIENTE);

        //Si la mesa estaba libre, ahora se ve como reservada
        if (mesa.getEstado() == EstadoMesa.LIBRE) {
            mesa.setEstado(EstadoMesa.RESERVADA);
            mesaRepository.save(mesa);
        }
        return convertir(reservacionRepository.save(nuevaReservacion));
    }
}
