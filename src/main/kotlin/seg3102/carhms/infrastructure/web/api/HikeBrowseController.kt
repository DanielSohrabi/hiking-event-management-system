package seg3102.carhms.infrastructure.web.api

import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import java.time.LocalDate

@RestController
class HikeBrowseController(
    private val browseHikes: BrowseHikes,
    private val currentUser: CurrentUser,
    private val profileFacade: ProfileFacade,
) {
    @GetMapping("/api/hikes")
    @Transactional(readOnly = true)
    fun browse(
        @RequestParam(name = "trailName", required = false) trailName: String?,
        @RequestParam(name = "date", required = false) date: LocalDate?,
        @RequestParam(name = "difficulty", required = false) difficulty: String?,
    ): List<HikeResultDto>? {
        val hikerId = currentUser.idOrNull()
            ?.let(profileFacade::getHikerByUserAccountId)
            ?.id

        return browseHikes.browseHikes(
            hikerId,
            HikeQueryDto(
                trailName = trailName,
                date = date,
                difficulty = difficultyOrdinal(difficulty),
            ),
        )
    }

    private fun difficultyOrdinal(value: String?): Int? {
        val name = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val difficulty = DifficultyLevel.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: throw ApiException.validation(
                listOf(
                    FieldError(
                        "difficulty",
                        "must be one of ${DifficultyLevel.entries.joinToString { it.name }}",
                    ),
                ),
            )
        return difficulty.ordinal
    }
}
