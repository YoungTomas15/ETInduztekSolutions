package duoc.induztek.backend.repository;

import duoc.induztek.backend.model.Visita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitaRepository extends JpaRepository<Visita, Long> {
    List<Visita> findAllByOrderByFechaHoraDesc();
    Optional<Visita> findByIdLocalAndTecnico(Long idLocal, String tecnico);
}
