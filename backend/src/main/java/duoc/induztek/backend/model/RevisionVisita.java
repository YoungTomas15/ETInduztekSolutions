package duoc.induztek.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/** Un equipo revisado dentro de una visita sincronizada. FK visita_id -> visitas.id */
@Entity
@Table(name = "revisiones")
public class RevisionVisita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El codigo del equipo es obligatorio")
    @Column(nullable = false)
    private String codigoEquipo;

    @NotBlank(message = "El tipo de equipo es obligatorio")
    @Column(nullable = false)
    private String tipoEquipo;

    /** "BUENO" o "MALO" */
    @NotBlank(message = "El estado es obligatorio")
    @Column(nullable = false)
    private String estado;

    @Column(length = 1000)
    private String justificacion;

    /** Mediciones en texto, ej: "AISLAMIENTO=1200.0 MΩ; RELACION=25.0 –" */
    @Column(length = 2000)
    private String mediciones;

    public RevisionVisita() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoEquipo() { return codigoEquipo; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public String getTipoEquipo() { return tipoEquipo; }
    public void setTipoEquipo(String tipoEquipo) { this.tipoEquipo = tipoEquipo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }

    public String getMediciones() { return mediciones; }
    public void setMediciones(String mediciones) { this.mediciones = mediciones; }
}
