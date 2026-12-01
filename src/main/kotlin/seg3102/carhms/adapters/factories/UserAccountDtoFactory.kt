package seg3102.carhms.adapters.factories

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.factories.UserAccountFactory
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import java.util.UUID


@Component
class UserAccountDtoFactory(
    private val passwordEncoder: PasswordEncoder,
) : UserAccountFactory {

    override fun createUserAccount(email: String, password: String, role: Role): UserAccount =
        UserAccount(UUID.randomUUID(), role, Credentials(email.trim().lowercase(), passwordEncoder.encode(password)!!))
}
