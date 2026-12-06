package seg3102.carhms.infrastructure.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import seg3102.carhms.application.services.HikeAccessService
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import seg3102.carhms.application.usecases.impl.GenerateTrailUsageReportImpl
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.reporting.facade.ReportingFacade
import seg3102.carhms.domain.reporting.facade.impl.ReportingFacadeImpl
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Clock

@Configuration
class ReportingConfiguration {
    @Bean
    fun reportingFacade(): ReportingFacade = ReportingFacadeImpl()

    @Bean
    fun generateTrailUsageReport(hikes: HikeFacade, trails: TrailFacade, reporting: ReportingFacade,
                                 access: HikeAccessService, clock: Clock): GenerateTrailUsageReport =
        GenerateTrailUsageReportImpl(hikes, trails, reporting, access, clock)
}
