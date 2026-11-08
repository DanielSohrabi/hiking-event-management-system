package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.factories.UserAccountFactory
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import java.util.UUID


class UserAccountFactoryStub: UserAccountFactory {
    override fun createUserAccount(email: String, password: String, role: Role): UserAccount {
        return UserAccount(UUID.randomUUID(), role, Credentials(email, password))
    }
}