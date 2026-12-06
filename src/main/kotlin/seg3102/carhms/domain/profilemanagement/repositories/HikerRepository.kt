package seg3102.carhms.domain.profilemanagement.repositories

import seg3102.carhms.domain.profilemanagement.entities.Hiker
import java.util.UUID

interface HikerRepository {
    fun findByUserAccountId(userId: UUID): Hiker? = null
    fun findAll(): List<Hiker> = emptyList()
    fun find(hikerId: UUID): Hiker?
    fun save(hiker: Hiker)
    fun add(hiker: Hiker)
}
