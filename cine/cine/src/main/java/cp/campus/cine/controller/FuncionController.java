package cp.campus.cine.controller;

import cp.campus.cine.dto.FuncionRequest;
import cp.campus.cine.dto.FuncionResponse;
import cp.campus.cine.service.FuncionService;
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
@RequestMapping("/api/funciones")
@Tag(name = "Funciones", description = "Creacion y consulta de funciones")
public class FuncionController {
    private final FuncionService funcionService;

    public FuncionController(FuncionService funcionService) {
        this.funcionService = funcionService;
    }

    @PostMapping
    @Operation(summary = "Crear Funciones")
    public ResponseEntity<FuncionResponse> crear(@Valid @RequestBody FuncionRequest request){
        FuncionResponse resultado = funcionService.crear(request);

        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resultado.id())
                .toUri();

        return ResponseEntity.created(ubicacion).body(resultado);
    }

    @GetMapping
    @Operation(summary = "Listar Funciones")
    public ResponseEntity<List<FuncionResponse>> listar(){
        return ResponseEntity.ok(funcionService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar Funciones Por ID")
    public ResponseEntity<FuncionResponse> buscarPorId(@PathVariable @Positive Long id){
        return funcionService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }

    @GetMapping("/pelicula/{peliculaId}")
    public ResponseEntity<List<FuncionResponse>> listarPorPelicula(@PathVariable("peliculaId") @Positive
                                                                         Long peliculaId){
        return ResponseEntity.ok(funcionService.listarPorPelicula(peliculaId));
    }
}
