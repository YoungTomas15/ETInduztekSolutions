package duoc.induztek.backend.controller;

import duoc.induztek.backend.exception.BadRequestException;
import duoc.induztek.backend.exception.ConflictException;
import duoc.induztek.backend.exception.ResourceNotFoundException;
import duoc.induztek.backend.exception.UnauthorizedException;
import duoc.induztek.backend.model.Tecnico;
import duoc.induztek.backend.model.TecnicoRequest;
import duoc.induztek.backend.service.TecnicoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// PRUEBA DE CONTROLADOR: levanta solo la capa web (rutas, JSON, validacion y manejo de errores).
// El servicio es un mock, asi que no se toca la base de datos.
@WebMvcTest(TecnicoController.class)
class TecnicoControllerTest {

    private static final String CLAVE_SECRETA = "clave-que-no-debe-salir";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TecnicoService service;

    @Test
    void listarDevuelve200SinLaClave() throws Exception {
        // Preparar
        when(service.findAll()).thenReturn(List.of(tecnico(1L, "Tecnico Demo", "tecnico@induztek.cl")));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/tecnicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].email").value("tecnico@induztek.cl"))
                .andExpect(jsonPath("$[0].clave").doesNotExist())
                .andExpect(content().string(not(containsString(CLAVE_SECRETA))));
    }

    @Test
    void buscarPorIdDevuelve200() throws Exception {
        // Preparar
        when(service.findById(2L)).thenReturn(tecnico(2L, "Ana Perez", "ana@induztek.cl"));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/tecnicos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Perez"))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void buscarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Tecnico no encontrado: 99"));

        // Ejecutar y verificar
        mockMvc.perform(get("/api/tecnicos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Tecnico no encontrado: 99"));
    }

    @Test
    void crearDevuelve201ConLocationYSinLaClave() throws Exception {
        // Preparar
        when(service.create(any(TecnicoRequest.class))).thenReturn(tecnico(3L, "Luis Rojas", "luis@induztek.cl"));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Luis Rojas", "luis@induztek.cl", CLAVE_SECRETA)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tecnicos/3"))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.clave").doesNotExist())
                .andExpect(content().string(not(containsString(CLAVE_SECRETA))));
    }

    @Test
    void crearConDatosInvalidosDevuelve400ConLosCamposConError() throws Exception {
        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "no-es-un-email", "clave123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombre").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void crearSinClaveDevuelve400() throws Exception {
        // Preparar
        when(service.create(any(TecnicoRequest.class))).thenThrow(new BadRequestException("La clave es obligatoria"));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nombre": "Luis Rojas", "email": "luis@induztek.cl" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La clave es obligatoria"));
    }

    @Test
    void crearConEmailDuplicadoDevuelve409() throws Exception {
        // Preparar
        when(service.create(any(TecnicoRequest.class)))
                .thenThrow(new ConflictException("Ya existe un técnico con ese email"));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Otra Ana", "ana@induztek.cl", "clave123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe un técnico con ese email"));
    }

    @Test
    void editarDevuelve200() throws Exception {
        // Preparar
        when(service.update(eq(2L), any(TecnicoRequest.class)))
                .thenReturn(tecnico(2L, "Ana Perez Soto", "ana@induztek.cl"));

        // Ejecutar y verificar
        mockMvc.perform(put("/api/tecnicos/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nombre": "Ana Perez Soto", "email": "ana@induztek.cl" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Perez Soto"))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void editarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        when(service.update(eq(99L), any(TecnicoRequest.class)))
                .thenThrow(new ResourceNotFoundException("Tecnico no encontrado: 99"));

        // Ejecutar y verificar
        mockMvc.perform(put("/api/tecnicos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Nadie", "nadie@induztek.cl", "clave123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        // Ejecutar y verificar
        mockMvc.perform(delete("/api/tecnicos/2"))
                .andExpect(status().isNoContent());
        verify(service).delete(2L);
    }

    @Test
    void eliminarIdInexistenteDevuelve404() throws Exception {
        // Preparar
        doThrow(new ResourceNotFoundException("Tecnico no encontrado: 99")).when(service).delete(99L);

        // Ejecutar y verificar
        mockMvc.perform(delete("/api/tecnicos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void loginCorrectoDevuelve200SinLaClave() throws Exception {
        // Preparar
        when(service.login("tecnico@induztek.cl", "tecnico123"))
                .thenReturn(tecnico(1L, "Tecnico Demo", "tecnico@induztek.cl"));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "tecnico@induztek.cl", "clave": "tecnico123" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Tecnico Demo"))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        // Preparar
        when(service.login("tecnico@induztek.cl", "mala"))
                .thenThrow(new UnauthorizedException("Credenciales invalidas"));

        // Ejecutar y verificar
        mockMvc.perform(post("/api/tecnicos/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "tecnico@induztek.cl", "clave": "mala" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    /** El tecnico simulado trae clave para comprobar que el JSON de respuesta la oculta. */
    private static Tecnico tecnico(Long id, String nombre, String email) {
        Tecnico tecnico = new Tecnico();
        tecnico.setId(id);
        tecnico.setNombre(nombre);
        tecnico.setEmail(email);
        tecnico.setClave(CLAVE_SECRETA);
        return tecnico;
    }

    private static String json(String nombre, String email, String clave) {
        return """
                { "nombre": "%s", "email": "%s", "clave": "%s" }
                """.formatted(nombre, email, clave);
    }
}
