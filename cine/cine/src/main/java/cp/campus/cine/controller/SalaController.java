package cp.campus.cine.controller;

import cp.campus.cine.dto.SalaRequest;
import cp.campus.cine.dto.SalaResponse;
import cp.campus.cine.service.SalaService;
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
@RequestMapping("/api/salas")
@Tag(name = "Salas", description = "Creacion y consulta de salas")
public class SalaController {
    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    @PostMapping
    @Operation(summary = "Crear Salas")
    public ResponseEntity<SalaResponse> crear(@Valid @RequestBody SalaRequest request){
        SalaResponse resultado = salaService.crear(request);

        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resultado.id())
                .toUri();

        return ResponseEntity.created(ubicacion).body(resultado);
    }

    @GetMapping
    @Operation(summary = "Listar Salas")
    public ResponseEntity<List<SalaResponse>> listar(){
        return ResponseEntity.ok(salaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar Salas Por ID")
    public ResponseEntity<SalaResponse> buscarPorId(@PathVariable @Positive Long id){
        return salaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }

}
