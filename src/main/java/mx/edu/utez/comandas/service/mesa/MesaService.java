package mx.edu.utez.comandas.service.mesa;

import mx.edu.utez.comandas.exception.customException.CustomBadRequestException;
import mx.edu.utez.comandas.exception.customException.CustomNotFoundException;
import mx.edu.utez.comandas.model.mesa.EstadoMesa;
import mx.edu.utez.comandas.model.mesa.Mesa;
import mx.edu.utez.comandas.model.mesa.dto.RequestMesaDTO;
import mx.edu.utez.comandas.repository.mesa.MesaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Servicios de las mesas y su maximo de comensales (HU-ADM-04)
@Service
public class MesaService {
    private final MesaRepository mesaRepository;

    public MesaService(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    private Mesa buscarMesa(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La mesa con id " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<Mesa> getAllMesas() {
        return mesaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Mesa getMesaById(Long id) {
        return buscarMesa(id);
    }

    @Transactional
    public Mesa createMesa(RequestMesaDTO payload) {
        if (mesaRepository.findByIdentificador(payload.getIdentificador()).isPresent()) {
            throw new CustomBadRequestException("El identificador de la mesa ya esta en uso");
        }
        Mesa nuevaMesa = new Mesa();
        nuevaMesa.setIdentificador(payload.getIdentificador());
        nuevaMesa.setMaxComensales(payload.getMaxComensales());
        nuevaMesa.setEstado(EstadoMesa.LIBRE); //toda mesa nueva inicia libre
        return mesaRepository.save(nuevaMesa);
    }

    @Transactional
    public Mesa updateMesa(Long id, RequestMesaDTO payload) {
        Mesa mesa = buscarMesa(id);

        mesaRepository.findByIdentificador(payload.getIdentificador()).ifPresent(otra -> {
            if (!otra.getId().equals(id)) {
                throw new CustomBadRequestException("El identificador de la mesa ya esta en uso");
            }
        });

        mesa.setIdentificador(payload.getIdentificador());
        mesa.setMaxComensales(payload.getMaxComensales());
        return mesaRepository.save(mesa);
    }
}
