package duoc.induztek.backend.service;

import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.model.RevisionVisita;
import duoc.induztek.backend.model.Visita;
import duoc.induztek.backend.repository.VisitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VisitaService {

    private final VisitaRepository repository;

    public VisitaService(VisitaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Visita> findAll() {
        return repository.findAllByOrderByFechaHoraDesc();
    }

    @Transactional(readOnly = true)
    public Visita findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visita no encontrada: " + id));
    }

    /**
     * Guarda el protocolo enviado por la app.
     * Si la misma visita (idLocal + tecnico) ya se habia enviado, devuelve la existente:
     * asi reintentar la sincronizacion no crea duplicados.
     */
    @Transactional
    public Visita sincronizar(Visita visita) {
        return repository.findByIdLocalAndTecnico(visita.getIdLocal(), visita.getTecnico())
                .orElseGet(() -> {
                    visita.setId(null);
                    visita.getRevisiones().forEach(r -> r.setId(null));
                    return repository.save(visita);
                });
    }

    /**
     * Reemplaza los datos editables de un protocolo ya sincronizado.
     * idLocal y tecnico no cambian: son la llave con la que la app reconoce la visita.
     */
    @Transactional
    public Visita update(Long id, Visita datos) {
        Visita visita = findById(id);
        visita.setCliente(datos.getCliente());
        visita.setInstalacion(datos.getInstalacion());
        visita.setObservaciones(datos.getObservaciones());
        visita.setFechaHora(datos.getFechaHora());
        reemplazarRevisiones(visita, datos.getRevisiones());
        return repository.save(visita);
    }

    // Se vacia y rellena la misma lista en vez de usar setRevisiones(): Hibernate necesita
    // seguir viendo la coleccion original para que orphanRemoval borre las revisiones antiguas.
    private void reemplazarRevisiones(Visita visita, List<RevisionVisita> nuevas) {
        nuevas.forEach(r -> r.setId(null));
        visita.getRevisiones().clear();
        visita.getRevisiones().addAll(nuevas);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
