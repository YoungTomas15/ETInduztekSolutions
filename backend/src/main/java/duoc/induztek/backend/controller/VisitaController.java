package duoc.induztek.backend.controller;

import duoc.induztek.backend.model.Visita;
import duoc.induztek.backend.service.VisitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/visitas")
public class VisitaController {

    private final VisitaService service;

    public VisitaController(VisitaService service) {
        this.service = service;
    }

    // GET /api/visitas
    @GetMapping
    public List<Visita> getAll() {
        return service.findAll();
    }

    // GET /api/visitas/{id}
    @GetMapping("/{id}")
    public Visita getById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/visitas  (la app envia el protocolo finalizado)
    @PostMapping
    public ResponseEntity<Visita> sincronizar(@Valid @RequestBody Visita visita) {
        Visita guardada = service.sincronizar(visita);
        return ResponseEntity.created(URI.create("/api/visitas/" + guardada.getId())).body(guardada);
    }

    // PUT /api/visitas/{id}  (mismo cuerpo que el POST)
    @PutMapping("/{id}")
    public Visita update(@PathVariable Long id, @Valid @RequestBody Visita visita) {
        return service.update(id, visita);
    }

    // DELETE /api/visitas/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
