package mx.edu.utez.comandas.service.orden;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.asignacion.Asignacion;
import mx.edu.utez.comandas.model.asignacion.EstadoAsignacion;
import mx.edu.utez.comandas.model.detalle_orden.DetalleOrden;
import mx.edu.utez.comandas.model.detalle_orden.dto.RequestDetalleOrdenDTO;
import mx.edu.utez.comandas.model.detalle_orden.dto.ResponseDetalleOrdenDTO;
import mx.edu.utez.comandas.model.orden.EstadoPreparacion;
import mx.edu.utez.comandas.model.orden.Orden;
import mx.edu.utez.comandas.model.orden.dto.RequestCreateOrdenDTO;
import mx.edu.utez.comandas.model.orden.dto.RequestUpdateEstadoOrdenDTO;
import mx.edu.utez.comandas.model.orden.dto.ResponseOrdenDTO;
import mx.edu.utez.comandas.model.platillo.Platillo;
import mx.edu.utez.comandas.model.usuario.Usuario;
import mx.edu.utez.comandas.repository.asignacion.AsignacionRepository;
import mx.edu.utez.comandas.repository.detalle_orden.DetalleOrdenRepository;
import mx.edu.utez.comandas.repository.orden.OrdenRepository;
import mx.edu.utez.comandas.repository.platillo.PlatilloRepository;
import mx.edu.utez.comandas.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//Servicios de las ordenes: tomar orden (HU-MES-03) y avance de preparacion en cocina (HU-COC-02)
@Service
public class OrdenService {
    private final OrdenRepository ordenRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final AsignacionRepository asignacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PlatilloRepository platilloRepository;

    public OrdenService(OrdenRepository ordenRepository,
                        DetalleOrdenRepository detalleOrdenRepository,
                        AsignacionRepository asignacionRepository,
                        UsuarioRepository usuarioRepository,
                        PlatilloRepository platilloRepository) {
        this.ordenRepository = ordenRepository;
        this.detalleOrdenRepository = detalleOrdenRepository;
        this.asignacionRepository = asignacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.platilloRepository = platilloRepository;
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

    private ResponseOrdenDTO convertir(Orden orden, List<DetalleOrden> detalles) {
        return new ResponseOrdenDTO(
                orden.getId(),
                orden.getAsignacion().getId(),
                orden.getAsignacion().getMesa().getId(),
                orden.getUsuario().getId(),
                orden.getFechaHora(),
                orden.getEstadoPreparacion(),
                detalles.stream().map(this::convertirDetalle).toList()
        );
    }

    //HU-MES-03: tomar la orden de una mesa ocupada
    @Transactional
    public ResponseOrdenDTO createOrden(RequestCreateOrdenDTO payload) {
        Asignacion asignacion = asignacionRepository.findById(payload.getIdAsignacion())
                .orElseThrow(() -> new CustomNotFoundException(
                        "La asignacion con id " + payload.getIdAsignacion() + " no existe"));
        Usuario usuario = usuarioRepository.findById(payload.getIdUsuario())
                .orElseThrow(() -> new CustomNotFoundException(
                        "El usuario con id " + payload.getIdUsuario() + " no existe"));

        //Solo se toma orden si la mesa esta ocupada (asignacion activa)
        if (asignacion.getEstado() != EstadoAsignacion.ACTIVA) {
            throw new CustomBadRequestException("Solo se puede tomar orden en una mesa ocupada");
        }
        if (!usuario.isActivo()) {
            throw new CustomBadRequestException("El usuario no esta activo");
        }

        //Primero validamos los platillos y armamos los renglones
        List<DetalleOrden> detalles = new ArrayList<>();
        for (RequestDetalleOrdenDTO item : payload.getDetalles()) {
            Platillo platillo = platilloRepository.findById(item.getIdPlatillo())
                    .orElseThrow(() -> new CustomNotFoundException(
                            "El platillo con id " + item.getIdPlatillo() + " no existe"));
            if (!platillo.isDisponible()) {
                throw new CustomBadRequestException("El platillo " + platillo.getNombre() + " esta agotado");
            }
            DetalleOrden detalle = new DetalleOrden();
            detalle.setPlatillo(platillo);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(platillo.getPrecio()); //se conserva el precio al momento de pedir
            detalle.setNotas(item.getNotas());
            detalles.add(detalle);
        }

        Orden nuevaOrden = new Orden();
        nuevaOrden.setAsignacion(asignacion);
        nuevaOrden.setUsuario(usuario);
        nuevaOrden.setFechaHora(LocalDateTime.now());
        nuevaOrden.setEstadoPreparacion(EstadoPreparacion.RECIBIDA);
        nuevaOrden = ordenRepository.save(nuevaOrden);

        for (DetalleOrden detalle : detalles) {
            detalle.setOrden(nuevaOrden);
        }
        detalles = detalleOrdenRepository.saveAll(detalles);
        return convertir(nuevaOrden, detalles);
    }

    //HU-COC-02: actualizar el avance de preparacion (recibida -> preparando -> lista -> entregada)
    @Transactional
    public ResponseOrdenDTO cambiarEstadoPreparacion(Long id, RequestUpdateEstadoOrdenDTO payload) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La orden con id " + id + " no existe"));

        EstadoPreparacion nuevoEstado = EstadoPreparacion.valueOf(payload.getEstado());
        EstadoPreparacion estadoActual = orden.getEstadoPreparacion();
        if (nuevoEstado.ordinal() != estadoActual.ordinal() + 1) {
            throw new CustomBadRequestException(
                    "El estado debe avanzar en orden: RECIBIDA, PREPARANDO, LISTA, ENTREGADA. Estado actual: "
                            + estadoActual);
        }
        orden.setEstadoPreparacion(nuevoEstado);
        orden = ordenRepository.save(orden);
        return convertir(orden, detalleOrdenRepository.findByOrdenId(orden.getId()));
    }
}
