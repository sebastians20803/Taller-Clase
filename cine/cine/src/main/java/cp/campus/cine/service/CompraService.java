package cp.campus.cine.service;

import cp.campus.cine.dto.BoletoRequest;
import cp.campus.cine.dto.BoletoResponse;
import cp.campus.cine.dto.CompraRequest;
import cp.campus.cine.dto.CompraResponse;
import cp.campus.cine.entity.Boleto;
import cp.campus.cine.entity.Compra;
import cp.campus.cine.entity.Funcion;
import cp.campus.cine.entity.Usuario;
import cp.campus.cine.repository.BoletoRepository;
import cp.campus.cine.repository.CompraRepository;
import cp.campus.cine.repository.FuncionRepository;
import cp.campus.cine.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Validated
@Transactional(readOnly = true)
public class CompraService {

    private static final BigDecimal TASA_DESCUENTO_ESTUDIANTE =
            new BigDecimal("0.20");

    private final CompraRepository compraRepository;
    private final FuncionRepository funcionRepository;
    private final BoletoRepository boletoRepository;
    private final UsuarioRepository usuarioRepository;

    public CompraService(
            CompraRepository compraRepository,
            FuncionRepository funcionRepository,
            BoletoRepository boletoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.compraRepository = compraRepository;
        this.funcionRepository = funcionRepository;
        this.boletoRepository = boletoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public CompraResponse crear(
            @NotNull @Valid CompraRequest request
    ) {
        Usuario usuario = usuarioActual();
        Compra compra = new Compra(usuario);
        Set<String> asientosIncluidos = new HashSet<>();

        for (BoletoRequest boleto : request.boletos()) {
            String asiento = boleto.funcionId()
                    + "-" + boleto.fila()
                    + "-" + boleto.numero();

            if (!asientosIncluidos.add(asiento)) {
                throw new IllegalArgumentException(
                        "El asiento está repetido: "
                                + boleto.fila() + "-" + boleto.numero()
                );
            }

            Funcion funcion = funcionRepository
                    .findById(boleto.funcionId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe la función con ID "
                                    + boleto.funcionId()
                    ));

            if (boletoRepository.existsByFuncion_IdAndFilaAndNumero(
                    funcion.getId(),
                    boleto.fila(),
                    boleto.numero()
            )) {
                throw new IllegalArgumentException(
                        "El asiento ya está vendido: "
                                + boleto.fila() + "-" + boleto.numero()
                );
            }

            compra.agregarBoleto(
                    funcion,
                    boleto.fila(),
                    boleto.numero()
            );
        }

        BigDecimal tasa = usuario.isEstudiante()
                ? TASA_DESCUENTO_ESTUDIANTE
                : BigDecimal.ZERO;

        compra.calcularTotales(tasa);

        Compra guardada = compraRepository.save(compra);

        return toResponse(guardada);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<CompraResponse> listar() {
        return compraRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public Optional<CompraResponse> buscarPorId(
            @NotNull @Positive Long id
    ) {
        Usuario usuario = usuarioActual();

        if (esAdmin()) {
            return compraRepository.findById(id)
                    .map(this::toResponse);
        }

        return compraRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public List<CompraResponse> listarMias() {
        Usuario usuario = usuarioActual();

        return compraRepository.findByUsuario_Id(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CompraResponse toResponse(Compra compra) {
        List<BoletoResponse> boletos =
                compra.getBoletos()
                        .stream()
                        .map(this::toBoletoResponse)
                        .toList();

        return new CompraResponse(
                compra.getId(),
                compra.getCliente(),
                compra.getSubtotal(),
                compra.getDescuento(),
                compra.getTotal(),
                boletos
        );
    }

    private BoletoResponse toBoletoResponse(
            Boleto boleto
    ) {
        return new BoletoResponse(
                boleto.getId(),
                boleto.getFuncion().getId(),
                boleto.getFuncion().getPelicula().getTitulo(),
                boleto.getFuncion().getSala().getNombre(),
                boleto.getFuncion().getFechaHora(),
                boleto.getFila(),
                boleto.getNumero(),
                boleto.getPrecioUnitario()
        );
    }

    private Usuario usuarioActual() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadCredentialsException(
                    "Autenticación requerida"
            );
        }

        Long usuarioId;
        try {
            usuarioId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new BadCredentialsException(
                    "Identidad inválida"
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new BadCredentialsException(
                        "Usuario no disponible"
                ));
    }

    private boolean esAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}
