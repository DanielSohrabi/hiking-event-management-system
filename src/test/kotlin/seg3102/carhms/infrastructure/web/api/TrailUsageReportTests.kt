package seg3102.carhms.infrastructure.web.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.dao.DataAccessResourceFailureException
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import tools.jackson.databind.json.JsonMapper
import java.time.LocalDate
import java.util.UUID

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:trail_reports;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "app.mail.retry-delay-ms=600000", "app.hikes.close-scheduler-cron=-", "app.hikes.reminder-scheduler-cron=-",
])
@AutoConfigureMockMvc
@Transactional
class TrailUsageReportTests {
    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var db: JdbcTemplate
    @Autowired lateinit var encoder: PasswordEncoder
    @Autowired lateinit var mapper: JsonMapper
    @MockitoSpyBean lateinit var hikes: HikeRepository
    private lateinit var admin: UUID
    private lateinit var token: String
    private val trail = UUID.fromString("00000000-0000-0000-0000-0000000000e1")
    private val start = LocalDate.of(2040, 1, 1)
    private val end = LocalDate.of(2040, 1, 31)

    @BeforeEach
    fun setup() {
        admin = UUID.randomUUID()
        db.update("INSERT INTO users (id,email,password_hash,role,enabled) VALUES (?,?,?,?,TRUE)",
            admin, "report-admin@example.test", encoder.encode("DemoPass123!"), "ADMINISTRATOR")
        token = login("report-admin@example.test")
    }

    @Test
    fun `reports persisted hikes with inclusive dates and confirmed participation only without writes`() {
        val participant = UUID.randomUUID()
        val account = UUID.randomUUID()
        db.update("INSERT INTO users (id,email,password_hash,role,enabled) VALUES (?,?,?,'HIKER',TRUE)",
            account, "report-participant@example.test", encoder.encode("DemoPass123!"))
        db.update("""INSERT INTO hikers (id,user_account_id,first_name,last_name,email,phone_number,date_of_birth,
            skill_level,membership_status,street,city,province,postal_code,emergency_contact_name,emergency_contact_phone)
            VALUES (?,?,'Report','Hiker','report-participant@example.test','6135550100','2000-01-01',
            'EXPERT','ACTIVE','1 Test St','Ottawa','ON','K1N6N5','Contact','6135550101')""", participant, account)
        val first = seedHike(start, "CLOSED")
        val last = seedHike(end, "FULL")
        val cancelled = seedHike(start.plusDays(1), "CANCELLED")
        seedHike(start.minusDays(1), "CLOSED")
        seedHike(end.plusDays(1), "OPEN")
        val otherTrail = db.queryForObject("SELECT id FROM trails WHERE id <> ? LIMIT 1", UUID::class.java, trail)!!
        seedHike(start, "CLOSED", otherTrail)
        listOf(first to "CONFIRMED", last to "CONFIRMED", first to "WAITLISTED",
            last to "CANCELLED", cancelled to "CANCELLED").forEach { (hike, status) ->
            db.update("INSERT INTO hike_signups (id,hike_id,hiker_id,joined_at,status) VALUES (?,?,?,CURRENT_TIMESTAMP,?)",
                UUID.randomUUID(), hike, participant, status)
        }
        val before = snapshot()
        mvc.perform(query()).andExpect(status().isOk)
            .andExpect(jsonPath("$.trailId").value(trail.toString()))
            .andExpect(jsonPath("$.startDate").value(start.toString()))
            .andExpect(jsonPath("$.endDate").value(end.toString()))
            .andExpect(jsonPath("$.numHikes").value(2))
            .andExpect(jsonPath("$.numParticipants").value(2))
            .andExpect(jsonPath("$.numCancelledHikes").value(1))
        assertEquals(before, snapshot())
    }

    @Test
    fun `same day reports and empty periods return accurate totals`() {
        seedHike(start, "OPEN")
        mvc.perform(query(endDate = start.toString())).andExpect(status().isOk)
            .andExpect(jsonPath("$.numHikes").value(1))
        mvc.perform(query(startDate = end.toString())).andExpect(status().isOk)
            .andExpect(jsonPath("$.numHikes").value(0))
            .andExpect(jsonPath("$.numParticipants").value(0))
            .andExpect(jsonPath("$.numCancelledHikes").value(0))
    }

    @Test
    fun `requires administrator for reports and trail choices`() {
        db.update("INSERT INTO users (id,email,password_hash,role,enabled) VALUES (?,?,?,'HIKER',TRUE)",
            UUID.randomUUID(), "report-hiker@example.test", encoder.encode("DemoPass123!"))
        val hikerToken = login("report-hiker@example.test")
        listOf("/api/admin/reports/trail-usage", "/api/admin/reports/trail-usage/trails").forEach { path ->
            mvc.perform(get(path)).andExpect(status().isUnauthorized)
            mvc.perform(get(path).header("Authorization", "Bearer $hikerToken")).andExpect(status().isForbidden)
        }
        mvc.perform(get("/api/admin/reports/trail-usage/trails").header("Authorization", "Bearer $token"))
            .andExpect(status().isOk).andExpect(jsonPath("$[0].id").exists()).andExpect(jsonPath("$[0].name").exists())
    }

    @Test
    fun `rejects reversed missing malformed dates and unknown trails`() {
        mvc.perform(query(startDate = end.plusDays(1).toString())).andExpect(status().isBadRequest)
        mvc.perform(query(startDate = "invalid")).andExpect(status().isBadRequest)
        mvc.perform(query(trailId = UUID.randomUUID().toString())).andExpect(status().isBadRequest)
        mvc.perform(get("/api/admin/reports/trail-usage").header("Authorization", "Bearer $token"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `database failures return an error instead of zero or partial totals`() {
        doThrow(DataAccessResourceFailureException("Unavailable")).`when`(hikes).findAll()
        mvc.perform(query()).andExpect(status().isServiceUnavailable)
            .andExpect(jsonPath("$.code").value("REPORT_UNAVAILABLE"))
            .andExpect(jsonPath("$.numHikes").doesNotExist())
    }

    private fun query(startDate: String = start.toString(), endDate: String = end.toString(), trailId: String = trail.toString()) =
        get("/api/admin/reports/trail-usage").header("Authorization", "Bearer $token")
            .param("trailId", trailId).param("startDate", startDate).param("endDate", endDate)

    private fun seedHike(day: LocalDate, state: String, trailId: UUID = trail): UUID {
        val id = UUID.randomUUID()
        db.update("""INSERT INTO hikes (id,creator_id,trail_id,title,description,capacity,difficulty,start_date,
            duration_seconds,registration_deadline,meeting_latitude,meeting_longitude,status)
            VALUES (?,?,?,'Report hike','Test',10,'EASY',?,3600,?,45.4,-75.7,?)""",
            id, admin, trailId, day.atTime(23,59), day.minusDays(1).atStartOfDay(), state)
        return id
    }

    private fun snapshot() = listOf("hikes", "hike_signups", "notifications", "email_outbox").map {
        db.queryForList("SELECT * FROM $it ORDER BY id")
    }

    private fun login(email: String): String {
        val response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("""{"email":"$email","password":"DemoPass123!"}"""))
            .andExpect(status().isOk).andReturn().response.contentAsString
        return mapper.readTree(response).path("token").asText()
    }
}
