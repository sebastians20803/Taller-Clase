package cp.campus.cine.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "compras")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String cliente;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal descuento;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(
            mappedBy = "compra",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Boleto> boletos = new ArrayList<>();

    public Compra(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException(
                    "El usuario de la compra es obligatorio"
            );
        }
        this.usuario = usuario;
        this.cliente = usuario.getNombre();
        this.subtotal = new BigDecimal("0.00");
        this.descuento = new BigDecimal("0.00");
        this.total = new BigDecimal("0.00");
    }

    public List<Boleto> getBoletos() {
        return Collections.unmodifiableList(boletos);
    }

    public void agregarBoleto(
            Funcion funcion,
            int fila,
            int numero
    ) {
        Boleto boleto = new Boleto(
                this,
                funcion,
                fila,
                numero
        );
        boletos.add(boleto);
    }

    public void calcularTotales(BigDecimal tasaDescuento) {
        if (boletos.isEmpty()) {
            throw new IllegalStateException(
                    "La compra debe tener al menos un boleto"
            );
        }

        if (tasaDescuento == null
                || tasaDescuento.signum() < 0
                || tasaDescuento.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(
                    "La tasa de descuento debe estar entre 0 y 1"
            );
        }

        subtotal = boletos.stream()
                .map(Boleto::getPrecioUnitario)
                .reduce(
                        new BigDecimal("0.00"),
                        BigDecimal::add
                )
                .setScale(2, RoundingMode.UNNECESSARY);

        descuento = subtotal.multiply(tasaDescuento)
                .setScale(2, RoundingMode.HALF_UP);

        total = subtotal.subtract(descuento);
    }
}
