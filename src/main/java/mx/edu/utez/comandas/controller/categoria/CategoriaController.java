package mx.edu.utez.comandas.controller.categoria;

import jakarta.validation.Valid;
import mx.edu.utez.comandas.model.categoria.Categoria;
import mx.edu.utez.comandas.model.categoria.dto.RequestCategoriaDTO;
import mx.edu.utez.comandas.service.categoria.CategoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categoria")
@CrossOrigin({"*"})
public class CategoriaController {
    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<Categoria>> getAllCategorias() {
        return ResponseEntity.status(200).body(categoriaService.getAllCategorias());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> getCategoriaById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(categoriaService.getCategoriaById(id));
    }

    @PostMapping
    public ResponseEntity<Categoria> createCategoria(@RequestBody @Valid RequestCategoriaDTO payload) {
        return ResponseEntity.status(201).body(categoriaService.createCategoria(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> updateCategoria(@PathVariable Long id,
                                                     @RequestBody @Valid RequestCategoriaDTO payload) {
        return ResponseEntity.status(200).body(categoriaService.updateCategoria(id, payload));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<Categoria> activarCategoria(@PathVariable Long id) {
        return ResponseEntity.status(200).body(categoriaService.cambiarEstado(id, true));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Categoria> desactivarCategoria(@PathVariable Long id) {
        return ResponseEntity.status(200).body(categoriaService.cambiarEstado(id, false));
    }
}
