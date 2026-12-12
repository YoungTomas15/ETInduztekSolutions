package duoc.induztek.backend.controller;

import duoc.induztek.backend.model.LoginRequest;
import duoc.induztek.backend.model.Tecnico;
import duoc.induztek.backend.model.TecnicoRequest;
import duoc.induztek.backend.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tecnicos")
public class TecnicoController {

    private final TecnicoService service;

    public TecnicoController(TecnicoService service) {
        this.service = service;
    }

    // GET /api/tecnicos
    @GetMapping
    public List<Tecnico> getAll() {
        return service.findAll();
    }

    // GET /api/tecnicos/{id}
    @GetMapping("/{id}")
    public Tecnico getById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/tecnicos  { "nombre": "...", "email": "...", "clave": "..." }
    @PostMapping
    public ResponseEntity<Tecnico> create(@Valid @RequestBody TecnicoRequest request) {
        Tecnico creado = service.create(request);
        return ResponseEntity.created(URI.create("/api/tecnicos/" + creado.getId())).body(creado);
    }

    // PUT /api/tecnicos/{id}  (la clave es opcional: si no viene, se mantiene)
    @PutMapping("/{id}")
    public Tecnico update(@PathVariable Long id, @Valid @RequestBody TecnicoRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/tecnicos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // POST /api/tecnicos/login  { "email": "...", "clave": "..." }
    @PostMapping("/login")
    public Tecnico login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.email(), request.clave());
    }
}
