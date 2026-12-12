package duoc.induztek.backend.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Protocolo de una visita que la app envia al terminar (sincronizacion).
 * Es una "foto" del protocolo: guarda los nombres de cliente e instalacion como texto
 * para no tener que replicar todas las tablas de la app.
 */
@Entity
@Table(name = "visitas",
       uniqueConstraints = @UniqueConstraint(columnNames = {"id_local", "tecnico"}))
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id que la visita tiene en Room (en el telefono). */
    @NotNull(message = "El id local es obligatorio")
    @Column(name = "id_local", nullable = false)
    private Long idLocal;

    @NotBlank(message = "El tecnico es obligatorio")
    @Column(nullable = false)
    private String tecnico;

    /** Fecha y hora en milisegundos (igual que en Room). */
    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private Long fechaHora;

    @NotBlank(message = "El cliente es obligatorio")
    @Column(nullable = false)
    private String cliente;

    @NotBlank(message = "La instalacion es obligatoria")
    @Column(nullable = false)
    private String instalacion;

    @Column(length = 1000)
    private String observaciones;

    /** Equipos revisados. Se guardan y borran junto con la visita (cascade). */
    @NotEmpty(message = "La visita debe tener al menos un equipo revisado")
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "visita_id", nullable = false)
    private List<@Valid RevisionVisita> revisiones = new ArrayList<>();

    public Visita() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdLocal() { return idLocal; }
    public void setIdLocal(Long idLocal) { this.idLocal = idLocal; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public Long getFechaHora() { return fechaHora; }
    public void setFechaHora(Long fechaHora) { this.fechaHora = fechaHora; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getInstalacion() { return instalacion; }
    public void setInstalacion(String instalacion) { this.instalacion = instalacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public List<RevisionVisita> getRevisiones() { return revisiones; }
    public void setRevisiones(List<RevisionVisita> revisiones) { this.revisiones = revisiones; }
}
