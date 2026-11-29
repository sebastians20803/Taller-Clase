package cp.campus.cine.service;

import cp.campus.cine.dto.PeliculaRequest;
import cp.campus.cine.dto.PeliculaResponse;
import cp.campus.cine.entity.Genero;
import cp.campus.cine.entity.Pelicula;
import cp.campus.cine.repository.GeneroRepository;
import cp.campus.cine.repository.PeliculaRepository;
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
public class PeliculaService {
    private final PeliculaRepository peliculaRepository;
    private final GeneroRepository generoRepository;

    public PeliculaService(PeliculaRepository peliculaRepository, GeneroRepository generoRepository) {
        this.peliculaRepository = peliculaRepository;
        this.generoRepository = generoRepository;
    }

    @Transactional
    public PeliculaResponse crear(@NotNull @Valid PeliculaRequest request) {
        Genero genero = generoRepository
                .findById(request.generoId())
                .orElseThrow(() -> new IllegalArgumentException("No existe el genero con el ID "
                        + request.generoId()));

        Pelicula pelicula = new Pelicula(
                request.titulo().strip(),
                request.duracionMinutos(),
                request.clasificacion(),
                genero
        );

        Pelicula guardada = peliculaRepository.save(pelicula);

        return toResponse(guardada);
    }

    public List<PeliculaResponse> listar() {
        return peliculaRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<PeliculaResponse> buscarPorId(@NotNull @Positive Long id) {
        return peliculaRepository.findById(id).map(this::toResponse);
    }

    public List<PeliculaResponse> listarPorGenero(@NotNull @Positive Long generoId){
        return peliculaRepository
                .findByGenero_Id(generoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PeliculaResponse toResponse(Pelicula pelicula){

        return new PeliculaResponse(
                pelicula.getId(),
                pelicula.getTitulo(),
                pelicula.getDuracionMinutos(),
                pelicula.getClasificacion(),
                pelicula.getGenero().getId(),
                pelicula.getGenero().getNombre()
        );
    }
}
