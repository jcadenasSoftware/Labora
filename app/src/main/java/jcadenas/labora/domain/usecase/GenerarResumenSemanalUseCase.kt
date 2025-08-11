package jcadenas.labora.domain.usecase

import jcadenas.labora.domain.model.WeeklySummary
import jcadenas.labora.domain.repository.LaboraRepository
import java.time.LocalDate

class GenerarResumenSemanalUseCase(private val repository: LaboraRepository) {
    suspend operator fun invoke(forDate: LocalDate = LocalDate.now()): WeeklySummary {
        return repository.weeklySummary(forDate)
    }
}
