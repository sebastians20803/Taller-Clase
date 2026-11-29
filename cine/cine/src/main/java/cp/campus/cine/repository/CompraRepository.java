package cp.campus.cine.repository;

import cp.campus.cine.entity.Compra;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Long> {

    @Override
    @EntityGraph(attributePaths = {
            "boletos",
            "boletos.funcion",
            "boletos.funcion.pelicula",
            "boletos.funcion.sala"
    })
    Optional<Compra> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {
            "boletos",
            "boletos.funcion",
            "boletos.funcion.pelicula",
            "boletos.funcion.sala"
    })
    List<Compra> findAll();

    @EntityGraph(attributePaths = {
            "boletos",
            "boletos.funcion",
            "boletos.funcion.pelicula",
            "boletos.funcion.sala"
    })
    List<Compra> findByUsuario_Id(Long usuarioId);

    @EntityGraph(attributePaths = {
            "boletos",
            "boletos.funcion",
            "boletos.funcion.pelicula",
            "boletos.funcion.sala"
    })
    Optional<Compra> findByIdAndUsuario_Id(
            Long id,
            Long usuarioId
    );
}
