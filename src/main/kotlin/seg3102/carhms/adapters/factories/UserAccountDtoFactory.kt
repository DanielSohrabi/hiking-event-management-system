package seg3102.carhms.adapters.factories

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.factories.UserAccountFactory
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import java.util.UUID


@Component
class UserAccountDtoFactory : UserAccountFactory {
    private val encoder = BCryptPasswordEncoder()

    override fun createUserAccount(email: String, password: String, role: Role): UserAccount =
        UserAccount(UUID.randomUUID(), role, Credentials(email.trim().lowercase(), encoder.encode(password)!!))
}
