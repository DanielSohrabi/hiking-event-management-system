package seg3102.carhms.domain.userauthentication.repositories

import seg3102.carhms.domain.userauthentication.entities.UserAccount
import java.util.UUID

interface UserAccountRepository {
    fun findByEmail(userAccountId: UUID): UserAccount?
    fun add(userAccount: UserAccount)
}