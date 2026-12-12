package duoc.induzteksolutions.repository.models

/** El protocolo completo de una visita: datos generales y equipos revisados con sus mediciones. */
data class ResumenVisita(
    val visita: Visita,
    val instalacion: Instalacion,
    val cliente: Cliente,
    val equipos: List<EquipoRevisado>
)

data class EquipoRevisado(
    val revision: RevisionDetalle,
    val mediciones: List<Medicion>
)
