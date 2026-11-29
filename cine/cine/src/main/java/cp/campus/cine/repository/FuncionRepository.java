package cp.campus.cine.repository;

import cp.campus.cine.entity.Funcion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FuncionRepository extends JpaRepository<Funcion, Long> {
    @Override
    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Funcion> findAll();

    @Override
    @EntityGraph(attributePaths = {"pelicula", "sala"})
    Optional<Funcion> findById(Long id);

    @EntityGraph(attributePaths = {"pelicula", "sala"})
    List<Funcion> findByPelicula_Id(Long peliculaId);
}
