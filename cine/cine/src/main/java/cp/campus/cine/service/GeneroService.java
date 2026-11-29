package cp.campus.cine.service;

import cp.campus.cine.dto.GeneroRequest;
import cp.campus.cine.dto.GeneroResponse;
import cp.campus.cine.entity.Genero;
import cp.campus.cine.repository.GeneroRepository;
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
public class GeneroService {

    private final GeneroRepository generoRepository;

    public GeneroService(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    @Transactional
    public GeneroResponse crear(@NotNull @Valid GeneroRequest request){
        Genero genero = new Genero(request.nombre().strip());

        Genero guardado = generoRepository.save(genero);

        return toResponse(guardado);
    }

    public List<GeneroResponse> listar(){
        return generoRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<GeneroResponse> buscarPorId(@NotNull @Positive Long id){
        return generoRepository.findById(id).map(this::toResponse);
    }

    private GeneroResponse toResponse(Genero genero){
        return new GeneroResponse(
                genero.getId(),
                genero.getNombre()
        );
    }
}
