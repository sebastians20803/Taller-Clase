package cp.campus.cine.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "salas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false)
    private Integer filas;

    @Column(nullable = false)
    private Integer asientosPorFila;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoSala tipo;

    public Sala(String nombre, Integer filas, Integer asientosPorFila, TipoSala tipo) {
        this.nombre = nombre;
        this.filas = filas;
        this.asientosPorFila = asientosPorFila;
        this.tipo = tipo;
    }

    public boolean tieneAsiento(int fila, int numero) {
        return fila >= 1 && fila <= filas && numero >= 1 && numero <= asientosPorFila;
    }
}
