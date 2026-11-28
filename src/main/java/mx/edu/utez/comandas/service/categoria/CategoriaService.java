package mx.edu.utez.comandas.service.categoria;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.categoria.Categoria;
import mx.edu.utez.comandas.model.categoria.dto.RequestCategoriaDTO;
import mx.edu.utez.comandas.repository.categoria.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Servicios de las categorias de platillos (HU-ADM-02)
@Service
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La categoria con id " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<Categoria> getAllCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria getCategoriaById(Long id) {
        return buscarCategoria(id);
    }

    @Transactional
    public Categoria createCategoria(RequestCategoriaDTO payload) {
        if (categoriaRepository.findByNombre(payload.getNombre()).isPresent()) {
            throw new CustomBadRequestException("El nombre de la categoria ya esta en uso");
        }
        Categoria nuevaCategoria = new Categoria();
        nuevaCategoria.setNombre(payload.getNombre());
        nuevaCategoria.setDescripcion(payload.getDescripcion());
        nuevaCategoria.setActiva(true);
        return categoriaRepository.save(nuevaCategoria);
    }

    @Transactional
    public Categoria updateCategoria(Long id, RequestCategoriaDTO payload) {
        Categoria categoria = buscarCategoria(id);

        categoriaRepository.findByNombre(payload.getNombre()).ifPresent(otra -> {
            if (!otra.getId().equals(id)) {
                throw new CustomBadRequestException("El nombre de la categoria ya esta en uso");
            }
        });

        categoria.setNombre(payload.getNombre());
        categoria.setDescripcion(payload.getDescripcion());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria cambiarEstado(Long id, boolean activa) {
        Categoria categoria = buscarCategoria(id);
        if (categoria.isActiva() == activa) {
            throw new CustomBadRequestException(
                    activa ? "La categoria ya esta activa" : "La categoria ya esta desactivada");
        }
        categoria.setActiva(activa);
        return categoriaRepository.save(categoria);
    }
}
