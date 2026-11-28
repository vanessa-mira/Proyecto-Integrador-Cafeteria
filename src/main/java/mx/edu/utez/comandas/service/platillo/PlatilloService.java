package mx.edu.utez.comandas.service.platillo;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.categoria.Categoria;
import mx.edu.utez.comandas.model.platillo.Platillo;
import mx.edu.utez.comandas.model.platillo.dto.RequestPlatilloDTO;
import mx.edu.utez.comandas.repository.categoria.CategoriaRepository;
import mx.edu.utez.comandas.repository.platillo.PlatilloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Servicios de los platillos y sus costos (HU-ADM-03)
@Service
public class PlatilloService {
    private final PlatilloRepository platilloRepository;
    private final CategoriaRepository categoriaRepository;

    public PlatilloService(PlatilloRepository platilloRepository, CategoriaRepository categoriaRepository) {
        this.platilloRepository = platilloRepository;
        this.categoriaRepository = categoriaRepository;
    }

    private Platillo buscarPlatillo(Long id) {
        return platilloRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El platillo con id " + id + " no existe"));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La categoria con id " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<Platillo> getAllPlatillos() {
        return platilloRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Platillo getPlatilloById(Long id) {
        return buscarPlatillo(id);
    }

    @Transactional
    public Platillo createPlatillo(RequestPlatilloDTO payload) {
        Platillo nuevoPlatillo = new Platillo();
        nuevoPlatillo.setNombre(payload.getNombre());
        nuevoPlatillo.setPrecio(payload.getPrecio());
        nuevoPlatillo.setDisponible(payload.getDisponible());
        nuevoPlatillo.setCategoria(buscarCategoria(payload.getIdCategoria()));
        return platilloRepository.save(nuevoPlatillo);
    }

    @Transactional
    public Platillo updatePlatillo(Long id, RequestPlatilloDTO payload) {
        Platillo platillo = buscarPlatillo(id);
        platillo.setNombre(payload.getNombre());
        platillo.setPrecio(payload.getPrecio());
        platillo.setDisponible(payload.getDisponible());
        platillo.setCategoria(buscarCategoria(payload.getIdCategoria()));
        return platilloRepository.save(platillo);
    }

    //Marcar un platillo como disponible o agotado
    @Transactional
    public Platillo cambiarDisponibilidad(Long id, boolean disponible) {
        Platillo platillo = buscarPlatillo(id);
        if (platillo.isDisponible() == disponible) {
            throw new CustomBadRequestException(
                    disponible ? "El platillo ya esta disponible" : "El platillo ya esta agotado");
        }
        platillo.setDisponible(disponible);
        return platilloRepository.save(platillo);
    }
}
