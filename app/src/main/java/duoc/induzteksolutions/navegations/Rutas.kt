package duoc.induzteksolutions.navegations

/** Rutas de navegación. Los ids viajan en la ruta y el ViewModel los lee con SavedStateHandle. */
object Rutas {
    const val ARG_VISITA_ID = "visitaId"
    const val ARG_REVISION_ID = "revisionId"
    const val ARG_EQUIPO_ID = "equipoId"

    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val VISITAS = "visitas"
    const val EQUIPOS = "equipos"
    const val CLIENTES = "clientes"
    const val TECNICOS = "tecnicos"
    const val PROTOCOLOS_SERVIDOR = "protocolos_servidor"

    val VISITA_FORM = "visita_form?$ARG_VISITA_ID={$ARG_VISITA_ID}"
    val RESUMEN = "resumen/{$ARG_VISITA_ID}"
    val REVISION_FORM = "revision_form/{$ARG_VISITA_ID}?$ARG_REVISION_ID={$ARG_REVISION_ID}"
    val EQUIPO_FORM = "equipo_form?$ARG_EQUIPO_ID={$ARG_EQUIPO_ID}"
    val HISTORIAL = "historial/{$ARG_EQUIPO_ID}"

    fun nuevaVisita() = "visita_form"
    fun editarVisita(visitaId: Long) = "visita_form?$ARG_VISITA_ID=$visitaId"
    fun resumen(visitaId: Long) = "resumen/$visitaId"
    fun nuevaRevision(visitaId: Long) = "revision_form/$visitaId"
    fun editarRevision(visitaId: Long, revisionId: Long) = "revision_form/$visitaId?$ARG_REVISION_ID=$revisionId"
    fun nuevoEquipo() = "equipo_form"
    fun editarEquipo(equipoId: Long) = "equipo_form?$ARG_EQUIPO_ID=$equipoId"
    fun historial(equipoId: Long) = "historial/$equipoId"
}
