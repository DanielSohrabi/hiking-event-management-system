package seg3102.carhms.infrastructure.security.credentials

class User() {
    var id: Long = 0
    var email: String = ""
    var password: String = ""
    var enabled: Boolean = true
    var role: ERole = ERole.ROLE_HIKER

    constructor(
        email: String,
        password: String,
        role: ERole = ERole.ROLE_HIKER,
        enabled: Boolean = true,
        id: Long = 0,
    ) : this() {
        this.id = id
        this.email = email
        this.password = password
        this.enabled = enabled
        this.role = role
    }
}
