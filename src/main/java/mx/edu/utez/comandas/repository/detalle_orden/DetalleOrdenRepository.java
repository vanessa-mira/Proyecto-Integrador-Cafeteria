package mx.edu.utez.comandas.repository.detalle_orden;

import mx.edu.utez.comandas.model.detalle_orden.DetalleOrden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
    List<DetalleOrden> findByOrdenId(Long idOrden);

    //todo lo consumido en una asignacion (todas sus ordenes)
    List<DetalleOrden> findByOrdenAsignacionId(Long idAsignacion);
}
