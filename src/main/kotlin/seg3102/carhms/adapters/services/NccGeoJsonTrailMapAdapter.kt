package seg3102.carhms.adapters.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Component
import seg3102.carhms.application.dtos.queries.LatLngDto
import seg3102.carhms.application.services.TrailMapService
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Component
class NccGeoJsonTrailMapAdapter(
    private val objectMapper: ObjectMapper,
    private val resourceLoader: ResourceLoader,
    @Value("\${app.trail-map.resource:classpath:data/ncc-trail-routes.geojson}")
    private val resourcePath: String,
) : TrailMapService {
    @Volatile
    private var cachedRoutes: Map<UUID, List<LatLngDto>>? = null

    override fun routePoints(trailId: UUID): List<LatLngDto> =
        routes().getValueOrEmpty(trailId)

    private fun routes(): Map<UUID, List<LatLngDto>> =
        cachedRoutes ?: synchronized(this) {
            cachedRoutes ?: loadRoutes().also { cachedRoutes = it }
        }

    private fun loadRoutes(): Map<UUID, List<LatLngDto>> {
        val resource = resourceLoader.getResource(resourcePath)
        require(resource.exists()) { "Trail route resource does not exist: $resourcePath" }
        val root = objectMapper.readTree(resource.inputStream)
        require(root.path("type").asText() == "FeatureCollection") {
            "Trail route resource must be a GeoJSON FeatureCollection"
        }
        val features = root.path("features")
        require(features.isArray) { "Trail route resource must contain a features array" }

        return features.toList().associate { feature: JsonNode ->
            val id = UUID.fromString(feature.path("properties").path("trailId").asText())
            val geometry = feature.path("geometry")
            require(geometry.path("type").asText() == "LineString") {
                "Trail route $id must use GeoJSON LineString geometry"
            }
            val coordinates = geometry.path("coordinates")
            require(coordinates.isArray && coordinates.size() >= 2) {
                "Trail route $id must contain at least two coordinates"
            }
            id to coordinates.toList().map { coordinate: JsonNode ->
                require(coordinate.isArray && coordinate.size() >= 2 &&
                    coordinate[0].isNumber && coordinate[1].isNumber
                ) { "Trail route $id contains an invalid coordinate" }
                val longitude = coordinate[0].asDouble()
                val latitude = coordinate[1].asDouble()
                require(latitude in -90.0..90.0 && longitude in -180.0..180.0) {
                    "Trail route $id contains coordinates outside valid ranges"
                }
                LatLngDto(latitude, longitude)
            }
        }
    }

    private fun Map<UUID, List<LatLngDto>>.getValueOrEmpty(id: UUID): List<LatLngDto> =
        this[id].orEmpty()
}
