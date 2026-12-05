package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.HikerJpaConverter
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.repositories.HikerRepository
import seg3102.carhms.infrastructure.jpa.dao.HikerJpaRepository
import java.util.UUID

@Component
class HikerJpaAdapter(
    private val hikerRepository: HikerJpaRepository,
    private val hikerJpaConverter: HikerJpaConverter
) : HikerRepository {

    @Transactional(readOnly = true)
    override fun findByUserAccountId(userId: UUID): Hiker? =
        hikerRepository.findByUserAccountId(userId)?.let { hikerJpaConverter.toModel(it) }

    @Transactional(readOnly = true)
    override fun findAll(): List<Hiker> =
        hikerRepository.findAll().map { hikerJpaConverter.toModel(it) }

    @Transactional(readOnly = true)
    override fun find(hikerId: UUID): Hiker? =
        hikerRepository.findById(hikerId).map { hikerJpaConverter.toModel(it) }.orElse(null)

    @Transactional
    override fun save(hiker: Hiker) {
        hikerRepository.save(hikerJpaConverter.toJpa(hiker))
    }

    @Transactional
    override fun add(hiker: Hiker) {
        hikerRepository.save(hikerJpaConverter.toJpa(hiker))
    }
}
