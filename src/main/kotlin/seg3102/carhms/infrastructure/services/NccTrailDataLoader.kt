package seg3102.carhms.infrastructure.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Component
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.repositories.TrailRepository
import seg3102.carhms.domain.trail.valueobjects.OpenSeason
import seg3102.carhms.domain.trail.valueobjects.Season
import seg3102.carhms.domain.trail.valueobjects.TrailLocation
import seg3102.carhms.domain.trail.valueobjects.TrailRoute
import java.util.UUID

@Component
class NccTrailDataLoader(
    private val trailRepository: TrailRepository,
    private val objectMapper: ObjectMapper,
    private val resourceLoader: ResourceLoader,
    @Value("\${app.trails.resource:classpath:data/ncc-trails.json}")
    private val resourcePath: String
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val resource = resourceLoader.getResource(resourcePath)
        require(resource.exists()) { "Trail data resource does not exist: $resourcePath" }

        val records = objectMapper.readTree(resource.inputStream)
        require(records.isArray) { "Trail data resource must contain a JSON array" }
        val existingIds = trailRepository.findAll().mapTo(mutableSetOf()) { it.id }
        records.forEach { record ->
            val trail = record.toTrail()
            if (existingIds.add(trail.id)) {
                trailRepository.save(trail)
            }
        }
    }

    private fun JsonNode.toTrail(): Trail = Trail(
        id = UUID.fromString(requiredText("id")),
        name = requiredText("name"),
        type = requiredText("type"),
        surface = requiredText("surface"),
        difficulty = DifficultyLevel.valueOf(requiredText("difficulty")),
        parkingAvail = requiredBoolean("parkingAvail"),
        hikingPermitted = requiredBoolean("hikingPermitted"),
        openSeason = OpenSeason(
            Season.valueOf(requiredText("season")),
            requiredText("startMonth"),
            requiredText("endMonth")
        ),
        trailLocation = TrailLocation(requiredText("sector"), requiredText("area")),
        trailRoute = TrailRoute(
            requiredNumber("latitude"),
            requiredNumber("longitude"),
            requiredText("path")
        )
    )

    private fun JsonNode.requiredText(field: String): String =
        path(field).takeIf { !it.isMissingNode && it.isTextual }?.asText()
            ?: throw IllegalArgumentException("Trail record field '$field' must be a string")

    private fun JsonNode.required(field: String): JsonNode =
        path(field).takeUnless { it.isMissingNode || it.isNull }
            ?: throw IllegalArgumentException("Trail record field '$field' is required")

    private fun JsonNode.requiredBoolean(field: String): Boolean =
        required(field).takeIf(JsonNode::isBoolean)?.asBoolean()
            ?: throw IllegalArgumentException("Trail record field '$field' must be a boolean")

    private fun JsonNode.requiredNumber(field: String): Double =
        required(field).takeIf(JsonNode::isNumber)?.asDouble()
            ?: throw IllegalArgumentException("Trail record field '$field' must be numeric")
}
