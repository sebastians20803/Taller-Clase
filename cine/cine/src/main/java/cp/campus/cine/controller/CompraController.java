package cp.campus.cine.controller;

import cp.campus.cine.dto.CompraRequest;
import cp.campus.cine.dto.CompraResponse;
import cp.campus.cine.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/compras")
@Tag(
        name = "Compras",
        description = "Creación y consulta de compras con sus boletos"
)
public class CompraController {

    private final CompraService compraService;

    public CompraController(
            CompraService compraService
    ) {
        this.compraService = compraService;
    }

    @PostMapping
    @Operation(
            summary = "Crear una compra",
            description = """
                    Recibe funciones y asientos.
                    El servidor obtiene los precios de cada función
                    y calcula subtotal, descuento y total.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Recurso creado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content
            )
    })
    public ResponseEntity<CompraResponse> crear(
            @Valid @RequestBody CompraRequest request
    ) {
        CompraResponse compra = compraService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(compra.id())
                .toUri();
        return ResponseEntity.created(ubicacion)
                .body(compra);
    }

    @GetMapping
    @Operation(summary = "Listar compras con sus boletos")
    public ResponseEntity<List<CompraResponse>> listar() {
        return ResponseEntity.ok(
                compraService.listar()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar una compra por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Recurso encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso inexistente",
                    content = @Content
            )
    })
    public ResponseEntity<CompraResponse> buscarPorId(
            @PathVariable("id") @Positive Long id
    ) {
        return compraService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @GetMapping("/mias")
    @Operation(summary = "Consultar mis compras")
    public ResponseEntity<List<CompraResponse>> listarMias() {
        return ResponseEntity.ok(
                compraService.listarMias()
        );
    }
}