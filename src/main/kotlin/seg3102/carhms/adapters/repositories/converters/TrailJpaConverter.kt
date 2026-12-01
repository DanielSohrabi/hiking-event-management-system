package seg3102.carhms.adapters.repositories.converters

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.valueobjects.OpenSeason
import seg3102.carhms.domain.trail.valueobjects.TrailLocation
import seg3102.carhms.domain.trail.valueobjects.TrailRoute
import seg3102.carhms.infrastructure.jpa.entities.TrailJpaEntity

@Mapper(
    componentModel = "spring",
    imports = [OpenSeason::class, TrailLocation::class, TrailRoute::class],
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface TrailJpaConverter {
    @Mapping(target = "openSeason", source = "openSeason.season")
    @Mapping(target = "openStartMonth", source = "openSeason.startMonth")
    @Mapping(target = "openEndMonth", source = "openSeason.endMonth")
    @Mapping(target = "sector", source = "trailLocation.sector")
    @Mapping(target = "area", source = "trailLocation.area")
    @Mapping(target = "startLatitude", source = "trailRoute.startingLatitude")
    @Mapping(target = "startLongitude", source = "trailRoute.startingLongitude")
    @Mapping(target = "path", source = "trailRoute.path")
    fun toJpa(trail: Trail): TrailJpaEntity

    @Mapping(
        target = "openSeason",
        expression = "java(new OpenSeason(entity.getOpenSeason(), entity.getOpenStartMonth(), entity.getOpenEndMonth()))"
    )
    @Mapping(
        target = "trailLocation",
        expression = "java(new TrailLocation(entity.getSector(), entity.getArea()))"
    )
    @Mapping(
        target = "trailRoute",
        expression = "java(new TrailRoute(entity.getStartLatitude(), entity.getStartLongitude(), entity.getPath()))"
    )
    fun toModel(entity: TrailJpaEntity): Trail
}
