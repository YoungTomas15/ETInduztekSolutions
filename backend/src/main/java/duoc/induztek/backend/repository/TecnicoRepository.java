package duoc.induztek.backend.repository;

import duoc.induztek.backend.model.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {
    List<Tecnico> findAllByOrderByNombreAsc();
    Optional<Tecnico> findByEmailAndClave(String email, String clave);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
