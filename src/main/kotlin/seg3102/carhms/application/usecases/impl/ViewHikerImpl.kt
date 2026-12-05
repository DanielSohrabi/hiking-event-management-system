package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.AddressCreateDto
import seg3102.carhms.application.dtos.responses.HikerViewDto
import seg3102.carhms.application.dtos.responses.LeaderCertificationViewDto
import seg3102.carhms.application.usecases.ViewHiker
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.util.UUID

class ViewHikerImpl(
    private val profileFacade: ProfileFacade,
) : ViewHiker {

    override fun getHiker(hikerId: UUID): HikerViewDto? =
        profileFacade.getUser(hikerId)?.let(::toViewDto)

    override fun getHikerByUserAccountId(userAccountId: UUID): HikerViewDto? =
        profileFacade.getUserByAccountId(userAccountId)?.let(::toViewDto)

    override fun getAllHikers(): List<HikerViewDto> =
        profileFacade.getAllHikers()
            .sortedWith(compareBy({ it.lastName.lowercase() }, { it.firstName.lowercase() }))
            .map(::toViewDto)

    private fun toViewDto(hiker: Hiker): HikerViewDto = HikerViewDto(
        id = hiker.id,
        userAccountId = hiker.userAccountId,
        firstName = hiker.firstName,
        lastName = hiker.lastName,
        email = hiker.email,
        phoneNumber = hiker.phoneNumber,
        dateOfBirth = hiker.dateOfBirth,
        skillLevel = hiker.skillLevel,
        membershipStatus = hiker.membershipStatus,
        homeAddress = AddressCreateDto(
            street = hiker.homeAddress.street,
            city = hiker.homeAddress.city,
            province = hiker.homeAddress.province,
            postalCode = hiker.homeAddress.postalCode,
        ),
        emergencyContactName = hiker.emergencyContact.name,
        emergencyContactPhone = hiker.emergencyContact.phoneNumber,
        legalGuardianName = hiker.legalGuardianName,
        organizerLevel = hiker.organizerLevel,
        certification = hiker.certification?.let { cert ->
            LeaderCertificationViewDto(
                id = cert.id,
                certificateNumber = cert.certificateNumber,
                issueDate = cert.issueDate,
                expiryDate = cert.expiryDate,
                organizerLevel = cert.organizerLevel,
            )
        },
    )
}
