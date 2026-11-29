package cp.campus.cine.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "generos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Genero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    public Genero(String nombre) {
        this.nombre = nombre;
    }
}
