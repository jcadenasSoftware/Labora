package jcadenas.labora.domain.usecase

import jcadenas.labora.data.database.JornadaEntity
import jcadenas.labora.domain.repository.LaboraRepository

class RegistrarJornadaUseCase(private val repository: LaboraRepository) {
    /**
     * Registra o actualiza la jornada laboral de un día.
     */
    suspend operator fun invoke(jornada: JornadaEntity) {
        repository.upsertJornada(jornada)
    }
}
