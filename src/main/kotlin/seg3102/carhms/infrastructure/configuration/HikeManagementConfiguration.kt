package seg3102.carhms.infrastructure.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import seg3102.carhms.application.services.*
import seg3102.carhms.application.usecases.*
import seg3102.carhms.application.usecases.impl.*
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Clock
import java.util.UUID

@Configuration
class HikeManagementConfiguration {
    @Bean
    fun cachedTrails(trails: TrailFacade): CachedTrailService = object : CachedTrailService {
        override fun findById(id: UUID) = trails.getTrail(id)
    }

    @Bean
    fun createHike(hikes: HikeFacade, access: HikeAccessService, trails: CachedTrailService, clock: Clock): CreateHike =
        CreateHikeImpl(hikes, access, trails, clock)

    @Bean
    fun cancelHike(hikes: HikeFacade, access: HikeAccessService, email: HikeEmailService,
                   retries: FailedHikeNotificationStore, clock: Clock): CancelHike =
        CancelHikeImpl(hikes, access, email, retries, clock)

    @Bean
    fun manageHikes(hikes: HikeFacade, trails: TrailFacade, profiles: ProfileFacade, access: HikeAccessService,
                    clock: Clock, trailMapService: TrailMapService): ManageHikes =
        ManageHikesImpl(hikes, trails, profiles, access, clock, trailMapService)

    @Bean
    fun browseHikes(hikes: HikeFacade, profiles: ProfileFacade, trails: TrailFacade,
                    trailMapService: TrailMapService): BrowseHikes =
        BrowseHikesImpl(profiles, hikes, trails, trailMapService)
}
