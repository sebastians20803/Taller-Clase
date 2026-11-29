package cp.campus.cine.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(
        name = "boletos",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_boletos_funcion_asiento",
                columnNames = {"funcion_id", "fila", "numero"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Boleto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funcion_id", nullable = false)
    private Funcion funcion;

    @Column(nullable = false)
    private Integer fila;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precioUnitario;

    Boleto(Compra compra, Funcion funcion, Integer fila, Integer numero) {
        if(compra == null || funcion == null){
            throw new IllegalArgumentException("La compra y la funcion son obligatorias");
        }

        if(!funcion.getSala().tieneAsiento(fila, numero)){
            throw new IllegalArgumentException("El asiento " + fila + "-" + numero + " no existe en la sala");
        }

        this.compra = compra;
        this.funcion = funcion;
        this.fila = fila;
        this.numero = numero;
        this.precioUnitario = funcion.getPrecio();
    }
}
