package seg3102.carhms.adapters.repositories.converters

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.valueobjects.Cancellation
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.infrastructure.jpa.entities.HikeJpaEntity
import seg3102.carhms.infrastructure.jpa.entities.SignUpJpaEntity
import java.time.Duration

@Mapper(
    componentModel = "spring",
    imports = [Cancellation::class, Duration::class, HikeSchedule::class, MeetingPoint::class],
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface HikeJpaConverter {
    @Mapping(target = "startDate", source = "schedule.startDate")
    @Mapping(target = "durationSeconds", expression = "java(hike.getSchedule().getDuration().getSeconds())")
    @Mapping(target = "registrationDeadline", source = "schedule.registrationDeadline")
    @Mapping(target = "meetingLatitude", source = "meetingPoint.latitude")
    @Mapping(target = "meetingLongitude", source = "meetingPoint.longitude")
    @Mapping(target = "cancelledBy", source = "cancellation.userId")
    @Mapping(target = "cancellationReason", source = "cancellation.reason")
    @Mapping(target = "cancelledAt", source = "cancellation.cancelledAt")
    @Mapping(
        target = "signUps",
        expression = "java(hike.snapshotSignUps().stream().map(this::toJpa).collect(java.util.stream.Collectors.toList()))"
    )
    fun toJpa(hike: Hike): HikeJpaEntity

    @Mapping(
        target = "schedule",
        expression = "java(new HikeSchedule(entity.getStartDate(), Duration.ofSeconds(entity.getDurationSeconds()), entity.getRegistrationDeadline()))"
    )
    @Mapping(
        target = "meetingPoint",
        expression = "java(new MeetingPoint(entity.getMeetingLatitude(), entity.getMeetingLongitude()))"
    )
    @Mapping(
        target = "cancellation",
        expression = "java(entity.getCancelledBy() != null && entity.getCancellationReason() != null && entity.getCancelledAt() != null ? new Cancellation(entity.getCancelledBy(), entity.getCancellationReason(), entity.getCancelledAt()) : null)"
    )
    fun toModel(entity: HikeJpaEntity): Hike

    fun toJpa(signUp: SignUp): SignUpJpaEntity

    fun toModel(signUp: SignUpJpaEntity): SignUp
}
