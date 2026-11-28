package mx.edu.utez.comandas.service.asignacion;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.asignacion.Asignacion;
import mx.edu.utez.comandas.model.asignacion.EstadoAsignacion;
import mx.edu.utez.comandas.model.asignacion.TipoOrigen;
import mx.edu.utez.comandas.model.asignacion.dto.RequestCreateAsignacionDTO;
import mx.edu.utez.comandas.model.asignacion.dto.ResponseAsignacionDTO;
import mx.edu.utez.comandas.model.mesa.EstadoMesa;
import mx.edu.utez.comandas.model.mesa.Mesa;
import mx.edu.utez.comandas.model.reservacion.EstadoReservacion;
import mx.edu.utez.comandas.model.reservacion.Reservacion;
import mx.edu.utez.comandas.model.usuario.Usuario;
import mx.edu.utez.comandas.repository.asignacion.AsignacionRepository;
import mx.edu.utez.comandas.repository.mesa.MesaRepository;
import mx.edu.utez.comandas.repository.reservacion.ReservacionRepository;
import mx.edu.utez.comandas.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

//Servicios para ocupar una mesa: asignacion al momento (HU-MES-01) o al iniciar una reservacion (HU-MES-02)
@Service
public class AsignacionService {
    private final AsignacionRepository asignacionRepository;
    private final MesaRepository mesaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservacionRepository reservacionRepository;

    public AsignacionService(AsignacionRepository asignacionRepository,
                             MesaRepository mesaRepository,
                             UsuarioRepository usuarioRepository,
                             ReservacionRepository reservacionRepository) {
        this.asignacionRepository = asignacionRepository;
        this.mesaRepository = mesaRepository;
        this.usuarioRepository = usuarioRepository;
        this.reservacionRepository = reservacionRepository;
    }

    private ResponseAsignacionDTO convertir(Asignacion asignacion) {
        return new ResponseAsignacionDTO(
                asignacion.getId(),
                asignacion.getMesa().getId(),
                asignacion.getUsuario().getId(),
                asignacion.getReservacion() == null ? null : asignacion.getReservacion().getId(),
                asignacion.getTipoOrigen(),
                asignacion.getNumComensales(),
                asignacion.getHoraInicio(),
                asignacion.getHoraFin(),
                asignacion.getEstado()
        );
    }

    //HU-MES-01: asignar una mesa a clientes que llegan sin reservacion
    @Transactional
    public ResponseAsignacionDTO createAsignacion(RequestCreateAsignacionDTO payload) {
        Mesa mesa = mesaRepository.findById(payload.getIdMesa())
                .orElseThrow(() -> new CustomNotFoundException("La mesa con id " + payload.getIdMesa() + " no existe"));
        Usuario usuario = usuarioRepository.findById(payload.getIdUsuario())
                .orElseThrow(() -> new CustomNotFoundException("El usuario con id " + payload.getIdUsuario() + " no existe"));

        if (!usuario.isActivo()) {
            throw new CustomBadRequestException("El usuario no esta activo");
        }
        if (mesa.getEstado() == EstadoMesa.OCUPADA) {
            throw new CustomBadRequestException("La mesa ya esta ocupada");
        }
        if (payload.getNumComensales() > mesa.getMaxComensales()) {
            throw new CustomBadRequestException(
                    "El numero de comensales excede el maximo de la mesa (" + mesa.getMaxComensales() + ")");
        }

        //No se puede asignar si una reservacion pendiente empieza dentro de la proxima hora
        LocalDateTime ahora = LocalDateTime.now();
        if (!reservacionRepository.findByMesaIdAndEstadoAndFechaHoraInicioBetween(
                mesa.getId(), EstadoReservacion.PENDIENTE, ahora, ahora.plusHours(1)).isEmpty()) {
            throw new CustomBadRequestException("La mesa tiene una reservacion que inicia en una hora o menos");
        }

        Asignacion nuevaAsignacion = new Asignacion();
        nuevaAsignacion.setMesa(mesa);
        nuevaAsignacion.setUsuario(usuario);
        nuevaAsignacion.setReservacion(null);
        nuevaAsignacion.setTipoOrigen(TipoOrigen.AL_MOMENTO);
        nuevaAsignacion.setNumComensales(payload.getNumComensales());
        nuevaAsignacion.setHoraInicio(ahora);
        nuevaAsignacion.setEstado(EstadoAsignacion.ACTIVA);

        //Al asignar, la mesa pasa a ocupada
        mesa.setEstado(EstadoMesa.OCUPADA);
        mesaRepository.save(mesa);
        return convertir(asignacionRepository.save(nuevaAsignacion));
    }

    //HU-MES-02: al llegar la hora de la reservacion, la mesa pasa a ocupada
    @Transactional
    public ResponseAsignacionDTO iniciarReservacion(Long idReservacion) {
        Reservacion reservacion = reservacionRepository.findById(idReservacion)
                .orElseThrow(() -> new CustomNotFoundException("La reservacion con id " + idReservacion + " no existe"));

        if (reservacion.getEstado() != EstadoReservacion.PENDIENTE) {
            throw new CustomBadRequestException("Solo se puede iniciar una reservacion pendiente");
        }
        Mesa mesa = reservacion.getMesa();
        if (mesa.getEstado() == EstadoMesa.OCUPADA) {
            throw new CustomBadRequestException("La mesa todavia esta ocupada");
        }

        Asignacion nuevaAsignacion = new Asignacion();
        nuevaAsignacion.setMesa(mesa);
        nuevaAsignacion.setUsuario(reservacion.getUsuario());
        nuevaAsignacion.setReservacion(reservacion);
        nuevaAsignacion.setTipoOrigen(TipoOrigen.RESERVACION);
        nuevaAsignacion.setNumComensales(reservacion.getNumComensales());
        nuevaAsignacion.setHoraInicio(LocalDateTime.now());
        nuevaAsignacion.setEstado(EstadoAsignacion.ACTIVA);

        reservacion.setEstado(EstadoReservacion.INICIADA);
        reservacionRepository.save(reservacion);
        mesa.setEstado(EstadoMesa.OCUPADA);
        mesaRepository.save(mesa);
        return convertir(asignacionRepository.save(nuevaAsignacion));
    }
}
