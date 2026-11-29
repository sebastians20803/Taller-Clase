package cp.campus.cine.controller;

import cp.campus.cine.dto.PeliculaRequest;
import cp.campus.cine.dto.PeliculaResponse;
import cp.campus.cine.service.PeliculaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/peliculas")
@Tag(name = "Peliculas", description = "Creacion y consulta de peliculas")
public class PeliculaController {
    private final PeliculaService peliculaService;

    public PeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @PostMapping
    @Operation(summary = "Crear Peliculas")
    public ResponseEntity<PeliculaResponse> crear(@Valid @RequestBody PeliculaRequest request){
        PeliculaResponse resultado = peliculaService.crear(request);

        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resultado.id())
                .toUri();

        return ResponseEntity.created(ubicacion).body(resultado);
    }

    @GetMapping
    @Operation(summary = "Listar Peliculas")
    public ResponseEntity<List<PeliculaResponse>> listar(){
        return ResponseEntity.ok(peliculaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar Peliculas Por ID")
    public ResponseEntity<PeliculaResponse> buscarPorId(@PathVariable @Positive Long id){
        return peliculaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }

    @GetMapping("/genero/{generoId}")
    public ResponseEntity<List<PeliculaResponse>> listarPorGenero(@PathVariable("generoId") @Positive
                                                                         Long generoId){
        return ResponseEntity.ok(peliculaService.listarPorGenero(generoId));
    }
}
