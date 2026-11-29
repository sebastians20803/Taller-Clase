package cp.campus.cine.service;

import cp.campus.cine.dto.SalaRequest;
import cp.campus.cine.dto.SalaResponse;
import cp.campus.cine.entity.Sala;
import cp.campus.cine.repository.SalaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    @Transactional
    public SalaResponse crear(@NotNull @Valid SalaRequest request){
        Sala sala = new Sala(
                request.nombre().strip(),
                request.filas(),
                request.asientosPorFila(),
                request.tipo()
        );

        Sala guardada = salaRepository.save(sala);

        return toResponse(guardada);
    }

    public List<SalaResponse> listar(){
        return salaRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<SalaResponse> buscarPorId(@NotNull @Positive Long id){
        return salaRepository.findById(id).map(this::toResponse);
    }

    private SalaResponse toResponse(Sala sala){
        return new SalaResponse(
                sala.getId(),
                sala.getNombre(),
                sala.getFilas(),
                sala.getAsientosPorFila(),
                sala.getTipo().name()
        );
    }
}
