package seg3102.carhms.adapters.repositories.converters

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import seg3102.carhms.infrastructure.jpa.entities.InvitationJpaEntity
import seg3102.carhms.infrastructure.jpa.entities.UserJpaEntity

@Mapper(
    componentModel = "spring",
    imports = [Credentials::class],
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface UserJpaConverter {
    @Mapping(
        target = "email",
        expression = "java(account.getCredentials().getEmail().trim().toLowerCase(java.util.Locale.ROOT))"
    )
    @Mapping(target = "passwordHash", source = "credentials.password")
    @Mapping(target = "enabled", constant = "true")
    fun toJpa(account: UserAccount): UserJpaEntity

    @Mapping(
        target = "credentials",
        expression = "java(new Credentials(entity.getEmail(), entity.getPasswordHash()))"
    )
    fun toModel(entity: UserJpaEntity): UserAccount

    fun toModel(entity: InvitationJpaEntity): Invitation

    fun toJpa(invitation: Invitation): InvitationJpaEntity
}
