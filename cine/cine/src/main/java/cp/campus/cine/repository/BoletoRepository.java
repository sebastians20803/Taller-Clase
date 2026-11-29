package cp.campus.cine.repository;

import cp.campus.cine.entity.Boleto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoletoRepository extends JpaRepository<Boleto, Long> {
    boolean existsByFuncion_IdAndFilaAndNumero(
            Long funcionId,
            Integer fila,
            Integer numero
    );
}
