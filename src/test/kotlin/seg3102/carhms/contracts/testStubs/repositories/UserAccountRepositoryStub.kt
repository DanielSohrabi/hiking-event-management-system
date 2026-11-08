package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.repositories.UserAccountRepository

class UserAccountRepositoryStub: UserAccountRepository {
    private val userAccounts = mutableMapOf<String, UserAccount>()

    override fun findByEmail(email: String): UserAccount? = userAccounts[email]

    override fun add(userAccount: UserAccount) {
        userAccounts[userAccount.credentials.email] = userAccount
    }
}