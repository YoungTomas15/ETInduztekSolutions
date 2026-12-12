package duoc.induztek.backend.service;

import duoc.induztek.backend.exception.BadRequestException;
import duoc.induztek.backend.exception.ConflictException;
import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.exception.UnauthorizedException;
import duoc.induztek.backend.model.Tecnico;
import duoc.induztek.backend.model.TecnicoRequest;
import duoc.induztek.backend.repository.TecnicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// PRUEBA UNITARIA: solo la logica de TecnicoService. El repositorio es un mock,
// asi que no se necesita MySQL ni levantar Spring.
@ExtendWith(MockitoExtension.class)
class TecnicoServiceTest {

    @Mock
    private TecnicoRepository repository;

    @InjectMocks
    private TecnicoService service;

    @Test
    void loginConCredencialesCorrectasDevuelveElTecnico() {
        // Preparar
        Tecnico demo = tecnico(1L, "Tecnico Demo", "tecnico@induztek.cl", "tecnico123");
        when(repository.findByEmailAndClave("tecnico@induztek.cl", "tecnico123")).thenReturn(Optional.of(demo));

        // Ejecutar (el email trae espacios, como si el usuario los escribiera por error)
        Tecnico resultado = service.login("  tecnico@induztek.cl ", "tecnico123");

        // Verificar
        assertThat(resultado).isSameAs(demo);
    }

    @Test
    void loginConClaveIncorrectaLanzaUnauthorized() {
        // Preparar
        when(repository.findByEmailAndClave("tecnico@induztek.cl", "mala")).thenReturn(Optional.empty());

        // Ejecutar
        Throwable error = catchThrowable(() -> service.login("tecnico@induztek.cl", "mala"));

        // Verificar
        assertThat(error).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void crearConEmailDuplicadoLanzaConflict() {
        // Preparar
        TecnicoRequest request = new TecnicoRequest("Otra Ana", "ana@induztek.cl", "clave123");
        when(repository.existsByEmail("ana@induztek.cl")).thenReturn(true);

        // Ejecutar
        Throwable error = catchThrowable(() -> service.create(request));

        // Verificar
        assertThat(error)
                .isInstanceOf(ConflictException.class)
                .hasMessage("Ya existe un técnico con ese email");
        verify(repository, never()).save(any());
    }

    @Test
    void crearSinClaveLanzaBadRequest() {
        // Preparar
        TecnicoRequest request = new TecnicoRequest("Luis Rojas", "luis@induztek.cl", "  ");

        // Ejecutar
        Throwable error = catchThrowable(() -> service.create(request));

        // Verificar
        assertThat(error).isInstanceOf(BadRequestException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void editarSinClaveMantieneLaClaveActual() {
        // Preparar
        Tecnico ana = tecnico(2L, "Ana Perez", "ana@induztek.cl", "ana123");
        TecnicoRequest request = new TecnicoRequest("Ana Perez Soto", "ana.perez@induztek.cl", null);
        when(repository.findById(2L)).thenReturn(Optional.of(ana));
        when(repository.existsByEmailAndIdNot("ana.perez@induztek.cl", 2L)).thenReturn(false);
        when(repository.save(any(Tecnico.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // Ejecutar
        Tecnico editado = service.update(2L, request);

        // Verificar
        assertThat(editado.getNombre()).isEqualTo("Ana Perez Soto");
        assertThat(editado.getEmail()).isEqualTo("ana.perez@induztek.cl");
        assertThat(editado.getClave()).isEqualTo("ana123");
    }

    @Test
    void eliminarIdInexistenteLanzaNotFound() {
        // Preparar
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Ejecutar
        Throwable error = catchThrowable(() -> service.delete(99L));

        // Verificar
        assertThat(error).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }

    private static Tecnico tecnico(Long id, String nombre, String email, String clave) {
        Tecnico tecnico = new Tecnico();
        tecnico.setId(id);
        tecnico.setNombre(nombre);
        tecnico.setEmail(email);
        tecnico.setClave(clave);
        return tecnico;
    }
}
