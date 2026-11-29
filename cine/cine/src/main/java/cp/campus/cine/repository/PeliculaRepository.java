package cp.campus.cine.repository;

import cp.campus.cine.entity.Pelicula;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {
    @Override
    @EntityGraph(attributePaths = "genero")
    List<Pelicula> findAll();

    @Override
    @EntityGraph(attributePaths = "genero")
    Optional<Pelicula> findById(Long id);

    @EntityGraph(attributePaths = "genero")
    List<Pelicula> findByGenero_Id(Long generoId);

    @EntityGraph(attributePaths = "genero")
    Optional<Pelicula> findByTitulo(String titulo);
}
