package duoc.induztek.backend.service;

import duoc.induztek.backend.exception.BadRequestException;
import duoc.induztek.backend.exception.ConflictException;
import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.exception.UnauthorizedException;
import duoc.induztek.backend.model.Tecnico;
import duoc.induztek.backend.model.TecnicoRequest;
import duoc.induztek.backend.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TecnicoService {

    static final String EMAIL_DUPLICADO = "Ya existe un técnico con ese email";

    private final TecnicoRepository repository;

    public TecnicoService(TecnicoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Tecnico> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Tecnico findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tecnico no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Tecnico login(String email, String clave) {
        return repository.findByEmailAndClave(email.trim(), clave)
                .orElseThrow(() -> new UnauthorizedException("Credenciales invalidas"));
    }

    @Transactional
    public Tecnico create(TecnicoRequest request) {
        if (!request.traeClave()) {
            throw new BadRequestException("La clave es obligatoria");
        }
        String email = request.email().trim();
        if (repository.existsByEmail(email)) {
            throw new ConflictException(EMAIL_DUPLICADO);
        }
        Tecnico tecnico = new Tecnico();
        tecnico.setNombre(request.nombre().trim());
        tecnico.setEmail(email);
        tecnico.setClave(request.clave());
        return repository.save(tecnico);
    }

    /** Si la peticion no trae clave, el tecnico conserva la que ya tenia. */
    @Transactional
    public Tecnico update(Long id, TecnicoRequest request) {
        Tecnico tecnico = findById(id);
        String email = request.email().trim();
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException(EMAIL_DUPLICADO);
        }
        tecnico.setNombre(request.nombre().trim());
        tecnico.setEmail(email);
        if (request.traeClave()) {
            tecnico.setClave(request.clave());
        }
        return repository.save(tecnico);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
