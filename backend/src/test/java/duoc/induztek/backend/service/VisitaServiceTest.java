package duoc.induztek.backend.service;

import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.model.RevisionVisita;
import duoc.induztek.backend.model.Visita;
import duoc.induztek.backend.repository.VisitaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// PRUEBA UNITARIA: solo la logica de VisitaService, con el repositorio simulado (sin MySQL).
@ExtendWith(MockitoExtension.class)
class VisitaServiceTest {

    @Mock
    private VisitaRepository repository;

    @InjectMocks
    private VisitaService service;

    @Test
    void sincronizarUnaVisitaYaEnviadaDevuelveLaExistenteSinDuplicarla() {
        // Preparar
        Visita yaGuardada = visita(10L, 7L, "tecnico@induztek.cl", revision("TR-01"));
        Visita reenviada = visita(null, 7L, "tecnico@induztek.cl", revision("TR-01"));
        when(repository.findByIdLocalAndTecnico(7L, "tecnico@induztek.cl")).thenReturn(Optional.of(yaGuardada));

        // Ejecutar
        Visita resultado = service.sincronizar(reenviada);

        // Verificar
        assertThat(resultado).isSameAs(yaGuardada);
        verify(repository, never()).save(any());
    }

    @Test
    void editarReemplazaLasRevisionesYConservaLaLlaveDeLaApp() {
        // Preparar
        RevisionVisita revisionAntigua = revision("TR-01");
        revisionAntigua.setId(100L);
        Visita guardada = visita(10L, 7L, "tecnico@induztek.cl", revisionAntigua);
        List<RevisionVisita> listaOriginal = guardada.getRevisiones();

        RevisionVisita revisionNueva = revision("TR-02");
        revisionNueva.setId(555L);
        Visita cambios = visita(null, 999L, "otro@induztek.cl", revisionNueva);
        cambios.setCliente("Cliente Nuevo");
        cambios.setObservaciones("Se reemplazo el equipo");

        when(repository.findById(10L)).thenReturn(Optional.of(guardada));
        when(repository.save(any(Visita.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // Ejecutar
        Visita editada = service.update(10L, cambios);

        // Verificar
        assertThat(editada.getCliente()).isEqualTo("Cliente Nuevo");
        assertThat(editada.getObservaciones()).isEqualTo("Se reemplazo el equipo");
        assertThat(editada.getRevisiones())
                .extracting(RevisionVisita::getCodigoEquipo)
                .containsExactly("TR-02");
        assertThat(editada.getRevisiones().getFirst().getId()).isNull();
        assertThat(editada.getRevisiones()).isSameAs(listaOriginal);
        assertThat(editada.getIdLocal()).isEqualTo(7L);
        assertThat(editada.getTecnico()).isEqualTo("tecnico@induztek.cl");
    }

    @Test
    void buscarIdInexistenteLanzaNotFound() {
        // Preparar
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Ejecutar
        Throwable error = catchThrowable(() -> service.findById(99L));

        // Verificar
        assertThat(error)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    private static Visita visita(Long id, Long idLocal, String tecnico, RevisionVisita revision) {
        Visita visita = new Visita();
        visita.setId(id);
        visita.setIdLocal(idLocal);
        visita.setTecnico(tecnico);
        visita.setFechaHora(1_765_000_000_000L);
        visita.setCliente("Minera Norte");
        visita.setInstalacion("Subestacion 1");
        visita.setRevisiones(new ArrayList<>(List.of(revision)));
        return visita;
    }

    private static RevisionVisita revision(String codigoEquipo) {
        RevisionVisita revision = new RevisionVisita();
        revision.setCodigoEquipo(codigoEquipo);
        revision.setTipoEquipo("TRANSFORMADOR");
        revision.setEstado("BUENO");
        revision.setMediciones("AISLAMIENTO=1200.0 MΩ");
        return revision;
    }
}
