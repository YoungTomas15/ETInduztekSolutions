package duoc.induzteksolutions.repository.network

import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.ResumenVisita

/** [AISLAMIENTO 1200 MΩ, RELACION 25 –] -> "AISLAMIENTO=1200.0 MΩ; RELACION=25.0 –" */
fun textoMediciones(mediciones: List<Medicion>): String =
    mediciones.joinToString("; ") { "${it.parametro}=${it.valor} ${it.unidad}" }

fun ResumenVisita.aVisitaRemota(): VisitaRemota = VisitaRemota(
    idLocal = visita.id,
    tecnico = visita.tecnico,
    fechaHora = visita.fechaHora,
    cliente = cliente.nombre,
    instalacion = instalacion.nombre,
    observaciones = visita.observaciones,
    revisiones = equipos.map { equipoRevisado ->
        RevisionRemota(
            codigoEquipo = equipoRevisado.revision.codigo,
            tipoEquipo = equipoRevisado.revision.tipo,
            estado = equipoRevisado.revision.estado,
            justificacion = equipoRevisado.revision.justificacion,
            mediciones = textoMediciones(equipoRevisado.mediciones)
        )
    }
)
