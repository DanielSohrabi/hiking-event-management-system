package seg3102.carhms.domain.userauthentication.repositories

import seg3102.carhms.domain.userauthentication.entities.UserAccount
import java.util.UUID

interface UserAccountRepository {
    fun findByEmail(email: String): UserAccount?
    fun find(id: UUID): UserAccount?
    fun add(userAccount: UserAccount)
}