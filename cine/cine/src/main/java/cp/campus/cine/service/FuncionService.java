package cp.campus.cine.service;

import cp.campus.cine.dto.FuncionRequest;
import cp.campus.cine.dto.FuncionResponse;
import cp.campus.cine.entity.Funcion;
import cp.campus.cine.entity.Pelicula;
import cp.campus.cine.entity.Sala;
import cp.campus.cine.repository.FuncionRepository;
import cp.campus.cine.repository.PeliculaRepository;
import cp.campus.cine.repository.SalaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class FuncionService {
    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final SalaRepository salaRepository;

    public FuncionService(
            FuncionRepository funcionRepository,
            PeliculaRepository peliculaRepository,
            SalaRepository salaRepository
    ) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.salaRepository = salaRepository;
    }

    @Transactional
    public FuncionResponse crear(@NotNull @Valid FuncionRequest request) {
        Pelicula pelicula = peliculaRepository
                .findById(request.peliculaId())
                .orElseThrow(() -> new IllegalArgumentException("No existe la pelicula con el ID "
                        + request.peliculaId()));

        Sala sala = salaRepository
                .findById(request.salaId())
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala con el ID "
                        + request.salaId()));

        BigDecimal precio = request.precio().setScale(2, RoundingMode.UNNECESSARY);

        Funcion funcion = new Funcion(
                pelicula,
                sala,
                request.fechaHora(),
                precio
        );

        Funcion guardada = funcionRepository.save(funcion);

        return toResponse(guardada);
    }

    public List<FuncionResponse> listar() {
        return funcionRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Optional<FuncionResponse> buscarPorId(@NotNull @Positive Long id) {
        return funcionRepository.findById(id).map(this::toResponse);
    }

    public List<FuncionResponse> listarPorPelicula(@NotNull @Positive Long peliculaId){
        return funcionRepository
                .findByPelicula_Id(peliculaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FuncionResponse toResponse(Funcion funcion){

        return new FuncionResponse(
                funcion.getId(),
                funcion.getPelicula().getId(),
                funcion.getPelicula().getTitulo(),
                funcion.getSala().getId(),
                funcion.getSala().getNombre(),
                funcion.getFechaHora(),
                funcion.getPrecio()
        );
    }
}
