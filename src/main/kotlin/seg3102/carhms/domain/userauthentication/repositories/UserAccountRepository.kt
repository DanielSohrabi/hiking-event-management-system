package seg3102.carhms.domain.userauthentication.repositories

import seg3102.carhms.domain.userauthentication.entities.UserAccount
import java.util.UUID

interface UserAccountRepository {
    fun getByEmail(userAccountId: UUID): UserAccount?
    fun save(userAccount: UserAccount)
}