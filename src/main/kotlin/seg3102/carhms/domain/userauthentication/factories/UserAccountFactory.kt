package seg3102.carhms.domain.userauthentication.factories

import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.UserAccount

interface UserAccountFactory {
    fun createUserAccount(email: String, password: String, role: Role): UserAccount
}