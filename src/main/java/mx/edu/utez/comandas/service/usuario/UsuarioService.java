package mx.edu.utez.comandas.service.usuario;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.rol.Rol;
import mx.edu.utez.comandas.model.usuario.Usuario;
import mx.edu.utez.comandas.model.usuario.dto.RequestCreateUsuarioDTO;
import mx.edu.utez.comandas.model.usuario.dto.RequestUpdateUsuarioDTO;
import mx.edu.utez.comandas.model.usuario.dto.ResponseUsuarioDTO;
import mx.edu.utez.comandas.repository.rol.RolRepository;
import mx.edu.utez.comandas.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Todos los servicios de la entidad Usuario (HU-ADM-01)
@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El usuario con id " + id + " no existe"));
    }

    private Rol buscarRol(Long id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El rol con id " + id + " no existe"));
    }

    private ResponseUsuarioDTO convertir(Usuario usuario) {
        return new ResponseUsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.isActivo(),
                usuario.getRol()
        );
    }

    @Transactional(readOnly = true)
    public List<ResponseUsuarioDTO> getAllUsers() {
        return usuarioRepository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public ResponseUsuarioDTO getUserById(Long id) {
        return convertir(buscarUsuario(id));
    }

    @Transactional
    public ResponseUsuarioDTO createUser(RequestCreateUsuarioDTO payload) {
        if (usuarioRepository.findByCorreo(payload.getCorreo()).isPresent()) {
            throw new CustomBadRequestException("El correo ya esta en uso");
        }
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(payload.getNombre());
        nuevoUsuario.setCorreo(payload.getCorreo());
        nuevoUsuario.setContrasenaHash(payload.getContrasena());
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRol(buscarRol(payload.getIdRol()));
        return convertir(usuarioRepository.save(nuevoUsuario));
    }

    @Transactional
    public ResponseUsuarioDTO updateUser(Long id, RequestUpdateUsuarioDTO payload) {
        Usuario usuario = buscarUsuario(id);

        usuarioRepository.findByCorreo(payload.getCorreo()).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new CustomBadRequestException("El correo ya esta en uso");
            }
        });

        usuario.setNombre(payload.getNombre());
        usuario.setCorreo(payload.getCorreo());
        usuario.setRol(buscarRol(payload.getIdRol()));
        return convertir(usuarioRepository.save(usuario));
    }

    @Transactional
    public ResponseUsuarioDTO cambiarEstado(Long id, boolean activo) {
        Usuario usuario = buscarUsuario(id);
        if (usuario.isActivo() == activo) {
            throw new CustomBadRequestException(
                    activo ? "El usuario ya esta activo" : "El usuario ya esta desactivado");
        }
        usuario.setActivo(activo);
        return convertir(usuarioRepository.save(usuario));
    }
}
