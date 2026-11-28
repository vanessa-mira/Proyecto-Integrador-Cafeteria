package mx.edu.utez.comandas.service.rol;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.model.rol.Rol;
import mx.edu.utez.comandas.model.rol.dto.RequestRolDTO;
import mx.edu.utez.comandas.repository.rol.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RolService {
    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> getAllRoles() {
        return rolRepository.findAll();
    }

    @Transactional
    public Rol createRol(RequestRolDTO payload) {
        if (rolRepository.findByNombre(payload.getNombre()).isPresent()) {
            throw new CustomBadRequestException("El rol ya existe");
        }
        Rol nuevoRol = new Rol();
        nuevoRol.setNombre(payload.getNombre());
        return rolRepository.save(nuevoRol);
    }
}
