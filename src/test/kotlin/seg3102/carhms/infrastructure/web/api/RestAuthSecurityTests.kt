package seg3102.carhms.infrastructure.web.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.infrastructure.jpa.dao.HikerJpaRepository
import seg3102.carhms.infrastructure.jpa.dao.InvitationJpaRepository
import seg3102.carhms.infrastructure.jpa.dao.UserJpaRepository
import seg3102.carhms.infrastructure.jpa.entities.InvitationJpaEntity
import seg3102.carhms.infrastructure.jpa.entities.UserJpaEntity
import seg3102.carhms.infrastructure.security.jwt.JwtService
import java.util.UUID

@SpringBootTest(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:carhms_rest_auth_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
    ],
)
@AutoConfigureMockMvc
class RestAuthSecurityTests {

    @Autowired
    private lateinit var mvc: MockMvc

    @Autowired
    private lateinit var userJpaRepository: UserJpaRepository

    @Autowired
    private lateinit var hikerJpaRepository: HikerJpaRepository

    @Autowired
    private lateinit var invitationJpaRepository: InvitationJpaRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @Autowired
    private lateinit var jwtService: JwtService

    private lateinit var seededUserId: UUID

    @BeforeEach
    fun setUp() {
        jdbc.update("DELETE FROM hike_signups")
        jdbc.update("DELETE FROM hikes")
        hikerJpaRepository.deleteAll()
        userJpaRepository.deleteAll()
        invitationJpaRepository.deleteAll()

        seededUserId = UUID.randomUUID()
        userJpaRepository.save(
            UserJpaEntity(
                id = seededUserId,
                email = "hiker@example.com",
                passwordHash = passwordEncoder.encode("SecretPass123!")!!,
                role = Role.HIKER,
                enabled = true,
            ),
        )
        invitationJpaRepository.save(
            InvitationJpaEntity(
                id = UUID.randomUUID(),
                invitationCode = "INVITE-2026",
            ),
        )
    }

    @Test
    fun `login returns 200 and valid jwt for valid credentials`() {
        val body = mvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"Hiker@Example.com","password":"SecretPass123!"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.token").isNotEmpty)
            .andExpect(jsonPath("$.userId").value(seededUserId.toString()))
            .andExpect(jsonPath("$.email").value("hiker@example.com"))
            .andExpect(jsonPath("$.role").value("ROLE_HIKER"))
            .andReturn()
            .response
            .contentAsString

        val token = Regex(""""token"\s*:\s*"([^"]+)"""").find(body)!!.groupValues[1]
        assertTrue(token.isNotBlank())
        assertEquals("hiker@example.com", jwtService.extractEmail(token))
        assertEquals("ROLE_HIKER", jwtService.extractRole(token))
        assertEquals(seededUserId, jwtService.extractUserId(token))
    }

    @Test
    fun `login returns 401 without browser challenge for invalid password`() {
        mvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"hiker@example.com","password":"WrongPassword!"}"""),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(header().doesNotExist("WWW-Authenticate"))
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
    }

    @Test
    fun `me requires bearer jwt without browser challenge`() {
        mvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized)
            .andExpect(header().doesNotExist("WWW-Authenticate"))

        mvc.perform(
            get("/api/auth/me")
                .header("Authorization", "Bearer invalid.jwt.token"),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(header().doesNotExist("WWW-Authenticate"))
    }

    @Test
    fun `me returns current user with valid bearer jwt`() {
        val token = loginAndExtractToken("hiker@example.com", "SecretPass123!")

        mvc.perform(
            get("/api/auth/me")
                .header("Authorization", "Bearer $token"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.userId").value(seededUserId.toString()))
            .andExpect(jsonPath("$.email").value("hiker@example.com"))
            .andExpect(jsonPath("$.role").value("ROLE_HIKER"))
    }

    @Test
    fun `admin routes reject unauthenticated with 401 and hiker role with 403`() {
        mvc.perform(get("/api/admin/users"))
            .andExpect(status().isUnauthorized)

        val token = loginAndExtractToken("hiker@example.com", "SecretPass123!")
        mvc.perform(
            get("/api/admin/users")
                .header("Authorization", "Bearer $token"),
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `public hikes route is permitted without auth`() {
        mvc.perform(get("/api/hikes"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
    }

    @Test
    fun `logout revokes the bearer token used for the request`() {
        val token = loginAndExtractToken("hiker@example.com", "SecretPass123!")

        mvc.perform(
            post("/api/auth/logout")
                .header("Authorization", "Bearer $token"),
        ).andExpect(status().isNoContent)

        mvc.perform(
            get("/api/auth/me")
                .header("Authorization", "Bearer $token"),
        ).andExpect(status().isUnauthorized)
    }

    @Test
    fun `register creates hiker account, returns jwt, and enforces duplicate and invitation rules`() {
        val payload = """
            {
              "email": "NewHiker@Example.com",
              "invitationCode": "INVITE-2026",
              "password": "StrongPass123!",
              "firstName": "Jane",
              "lastName": "Doe",
              "phoneNumber": "613-555-0100",
              "homeAddress": {
                "street": "123 Trail Way",
                "city": "Ottawa",
                "province": "ON",
                "postalCode": "K1A 0B1"
              },
              "dateOfBirth": "1998-05-14",
              "emergencyContactName": "John Doe",
              "emergencyContactPhone": "613-555-0101",
              "skillLevel": "INTERMEDIATE"
            }
        """.trimIndent()

        val responseBody = mvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.email").value("newhiker@example.com"))
            .andExpect(jsonPath("$.role").value("ROLE_HIKER"))
            .andExpect(jsonPath("$.token").isNotEmpty)
            .andReturn()
            .response
            .contentAsString

        val token = Regex(""""token"\s*:\s*"([^"]+)"""").find(responseBody)!!.groupValues[1]
        assertNotNull(userJpaRepository.findByEmailIgnoreCase("newhiker@example.com"))
        assertFalse(hikerJpaRepository.findAll().toList().isEmpty())

        mvc.perform(
            get("/api/auth/me")
                .header("Authorization", "Bearer $token"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.email").value("newhiker@example.com"))

        // Duplicate email -> 400 BAD_REQUEST (rejected by RegisterHiker use case)
        mvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("REGISTRATION_REJECTED"))

        // Invitation codes are one-time use: reusing it with a different email -> 400 BAD_REQUEST
        mvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload.replace("NewHiker@Example.com", "second@example.com")),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("REGISTRATION_REJECTED"))

        // Invalid invitation -> 400 BAD_REQUEST
        mvc.perform(
            post("/api/auth/register")
                .header("Origin", "http://127.0.0.1:4200")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload.replace("NewHiker@Example.com", "another@example.com").replace("INVITE-2026", "BAD-CODE")),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("REGISTRATION_REJECTED"))
            .andExpect(jsonPath("$.message").value("Invalid invitation code or email already registered"))
            .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:4200"))
    }

    private fun loginAndExtractToken(email: String, password: String): String {
        val body = mvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"$email","password":"$password"}"""),
        )
            .andExpect(status().isOk)
            .andReturn()
            .response
            .contentAsString
        return Regex(""""token"\s*:\s*"([^"]+)"""").find(body)!!.groupValues[1]
    }
}
