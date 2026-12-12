package duoc.induztek.backend.controller;

import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.model.RevisionVisita;
import duoc.induztek.backend.model.Visita;
import duoc.induztek.backend.service.VisitaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// PRUEBA DE CONTROLADOR: solo la capa web de /api/visitas, con el servicio simulado (sin MySQL).
@WebMvcTest(VisitaController.class)
class VisitaControllerTest {

    /** Mismo JSON que envia la app con Retrofit, tanto en el POST como en el PUT. */
    private static final String VISITA_JSON = """
            {
              "idLocal": 7,
              "tecnico": "tecnico@induztek.cl",
              "fechaHora": 1765000000000,
              "cliente": "Minera Norte",
              "instalacion": "Subestacion 1",
              "observaciones": "Sin novedades",
              "revisiones": [
                {
                  "codigoEquipo": "TR-01",
                  "tipoEquipo": "TRANSFORMADOR",
                  "estado": "BUENO",
                  "mediciones": "AISLAMIENTO=1200.0 MΩ"
                }
              ]
            }
            """;

    private static final String VISITA_SIN_REVISIONES_JSON = """
            {
              "idLocal": 7,
              "tecnico": "tecnico@induztek.cl",
              "fechaHora": 1765000000000,
              "cliente": "Minera Norte",
              "instalacion": "Subestacion 1",
              "revisiones": []
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VisitaService service;

    @Test
    void listarDevuelve200() throws Exception {
        // Preparar
        when(service.findAll()).thenReturn(List.of(visita(10L)));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/visitas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void buscarPorIdDevuelve200ConSusRevisiones() throws Exception {
        // Preparar
        when(service.findById(10L)).thenReturn(visita(10L));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/visitas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Minera Norte"))
                .andExpect(jsonPath("$.revisiones[0].codigoEquipo").value("TR-01"));
    }

    @Test
    void buscarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Visita no encontrada: 99"));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/visitas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Visita no encontrada: 99"));
    }

    @Test
    void sincronizarDevuelve201ConLocation() throws Exception {
        // Preparar
        when(service.sincronizar(any(Visita.class))).thenReturn(visita(10L));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/visitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VISITA_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/visitas/10"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void sincronizarSinRevisionesDevuelve400() throws Exception {
        // Ejecutar y verificar
        mockMvc.perform(post("/api/visitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VISITA_SIN_REVISIONES_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.revisiones").exists());
        verify(service, never()).sincronizar(any());
    }

    @Test
    void editarDevuelve200ConLaVisitaActualizada() throws Exception {
        // Preparar
        Visita editada = visita(10L);
        editada.setObservaciones("Sin novedades");
        when(service.update(eq(10L), any(Visita.class))).thenReturn(editada);

        // Ejecutar y verificar
        mockMvc.perform(put("/api/visitas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VISITA_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.observaciones").value("Sin novedades"));
    }

    @Test
    void editarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        when(service.update(eq(99L), any(Visita.class)))
                .thenThrow(new ResourceNotFoundException("Visita no encontrada: 99"));

        // Ejecutar y verificar
        mockMvc.perform(put("/api/visitas/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VISITA_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void editarSinRevisionesDevuelve400() throws Exception {
        // Ejecutar y verificar
        mockMvc.perform(put("/api/visitas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VISITA_SIN_REVISIONES_JSON))
                .andExpect(status().isBadRequest());
        verify(service, never()).update(any(), any());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        // Ejecutar y verificar
        mockMvc.perform(delete("/api/visitas/10"))
                .andExpect(status().isNoContent());
        verify(service).delete(10L);
    }

    @Test
    void eliminarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        doThrow(new ResourceNotFoundException("Visita no encontrada: 99")).when(service).delete(99L);

        // Ejecutar y verificar
        mockMvc.perform(delete("/api/visitas/99"))
                .andExpect(status().isNotFound());
    }

    private static Visita visita(Long id) {
        RevisionVisita revision = new RevisionVisita();
        revision.setId(1L);
        revision.setCodigoEquipo("TR-01");
        revision.setTipoEquipo("TRANSFORMADOR");
        revision.setEstado("BUENO");

        Visita visita = new Visita();
        visita.setId(id);
        visita.setIdLocal(7L);
        visita.setTecnico("tecnico@induztek.cl");
        visita.setFechaHora(1_765_000_000_000L);
        visita.setCliente("Minera Norte");
        visita.setInstalacion("Subestacion 1");
        visita.setRevisiones(new ArrayList<>(List.of(revision)));
        return visita;
    }
}
