package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.repositories.UserAccountRepository
import java.util.UUID

class UserAccountRepositoryStub: UserAccountRepository {
    private val userAccounts = mutableMapOf<String, UserAccount>()

    override fun findByEmail(email: String): UserAccount? = userAccounts[email]

    override fun find(id: UUID): UserAccount? =
        userAccounts.values.firstOrNull { it.id == id }

    override fun add(userAccount: UserAccount) {
        userAccounts[userAccount.credentials.email] = userAccount
    }
}