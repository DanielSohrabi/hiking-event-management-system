package seg3102.carhms.infrastructure.web.api

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.mail.MailSendException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import seg3102.carhms.adapters.services.MailEmailService
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.infrastructure.services.HikeEmailQueue
import tools.jackson.databind.json.JsonMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:hike_management;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "app.mail.retry-delay-ms=600000", "app.hikes.close-scheduler-cron=-", "app.hikes.reminder-scheduler-cron=-",
])
@AutoConfigureMockMvc
class HikeManagementTests {
    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var db: JdbcTemplate
    @Autowired lateinit var encoder: PasswordEncoder
    @Autowired lateinit var mapper: JsonMapper
    @Autowired lateinit var outbox: HikeEmailQueue
    @Autowired lateinit var notificationFacade: NotificationFacade
    @Autowired @field:Qualifier("mailEmailService")
    lateinit var defaultEmail: seg3102.carhms.application.services.EmailService
    @MockitoBean lateinit var smtp: MailEmailService
    lateinit var organizer: UUID
    lateinit var token: String
    val trail = "00000000-0000-0000-0000-0000000000e1"
    val day: LocalDate get() = LocalDate.now().plusDays(7)

    @BeforeEach
    fun setup() {
        db.update("DELETE FROM email_outbox")
        db.update("DELETE FROM notifications")
        db.update("DELETE FROM hike_signups")
        db.update("DELETE FROM hikes")
        db.update("DELETE FROM hikers")
        db.update("DELETE FROM users")
        organizer = user("organizer@example.test", approved = true)
        token = login("organizer@example.test")
    }

    @Test
    fun `other use cases retain the existing email service`() {
        assertSame(smtp, defaultEmail)
        defaultEmail.sendEmail("hiker@example.test", "Sign-up confirmed")
        verify(smtp).sendEmail("hiker@example.test", "Sign-up confirmed")
        assertEquals(0, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
    }

    @Test
    fun `notification email retries after SMTP failure instead of failing synchronously`() {
        notificationFacade.waitListPromotion(UUID.randomUUID(), "hiker@example.test", UUID.randomUUID())

        verify(smtp, never()).sendEmail(anyString(), anyString())
        assertEquals(1, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))

        doThrow(MailSendException("SMTP unavailable"))
            .`when`(smtp).sendEmail("hiker@example.test", "Waitlist Promotion\nA spot has opened up and your sign-up has been confirmed.")
        outbox.deliverPending()
        assertEquals(1, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))

        reset(smtp)
        outbox.deliverPending()
        verify(smtp).sendEmail("hiker@example.test", "Waitlist Promotion\nA spot has opened up and your sign-up has been confirmed.")
        assertEquals(0, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
    }

    @Test
    fun `creates from cached trail and returns own persisted hikes`() {
        val id = create()
        mvc.perform(get("/api/manage/hikes").header("Authorization", "Bearer $token"))
            .andExpect(status().isOk).andExpect(jsonPath("$.canCreate").value(true))
            .andExpect(jsonPath("$.hikes[0].id").value(id)).andExpect(jsonPath("$.hikes[0].status").value("OPEN"))
        assertEquals(organizer, db.queryForObject("SELECT creator_id FROM hikes WHERE id=?", UUID::class.java, UUID.fromString(id)))
        assertEquals("EASY", db.queryForObject("SELECT difficulty FROM hikes WHERE id=?", String::class.java, UUID.fromString(id)))
        assertEquals(45.414, db.queryForObject("SELECT meeting_latitude FROM hikes WHERE id=?", Double::class.java, UUID.fromString(id)))
    }

    @Test
    fun `publicly browses hikes with filters and optional signed-in hiker`() {
        val id = create()
        val trailName = checkNotNull(db.queryForObject(
            "SELECT name FROM trails WHERE id=?",
            String::class.java,
            UUID.fromString(trail),
        ))

        mvc.perform(
            get("/api/hikes")
                .param("trailName", trailName)
                .param("date", day.toString())
                .param("difficulty", "easy"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].trailName").value(trailName))
            .andExpect(jsonPath("$[0].organizerName").value("Demo Hiker"))
            .andExpect(jsonPath("$[0].isOrganizer").value(false))
            .andExpect(jsonPath("$[0].routePoints.length()").value(5))
            .andExpect(jsonPath("$[0].meetingLatitude").value(45.414))
            .andExpect(jsonPath("$[0].meetingLongitude").value(-75.522))

        mvc.perform(
            get("/api/hikes")
                .header("Authorization", "Bearer $token")
                .param("trailName", trailName)
                .param("date", day.toString())
                .param("difficulty", "EASY"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].isOrganizer").value(true))

        mvc.perform(get("/api/hikes").param("difficulty", "unlisted"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.fieldErrors[0].field").value("difficulty"))
    }

    @Test
    fun `trail options include route points for the create hike map`() {
        mvc.perform(
            get("/api/manage/trails").header("Authorization", "Bearer $token"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].routePoints.length()").value(org.hamcrest.Matchers.greaterThan(1)))
    }

    @Test
    fun `manual hike triggers require an administrator and close future hikes immediately`() {
        val hikeId = create()

        mvc.perform(post("/api/admin/triggers/close-hikes"))
            .andExpect(status().isUnauthorized)
        mvc.perform(post("/api/admin/triggers/close-hikes").header("Authorization", "Bearer $token"))
            .andExpect(status().isForbidden)

        user("admin@example.test", admin = true)
        val adminToken = login("admin@example.test")
        mvc.perform(post("/api/admin/triggers/close-hikes").header("Authorization", "Bearer $adminToken"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.selected").value(1))
            .andExpect(jsonPath("$.succeeded").value(1))
            .andExpect(jsonPath("$.failedHikeIds.length()").value(0))

        assertEquals(
            "CLOSED",
            db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(hikeId)),
        )
        mvc.perform(post("/api/admin/triggers/send-reminders").header("Authorization", "Bearer $adminToken"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.selected").value(0))
            .andExpect(jsonPath("$.succeeded").value(0))
    }

    @Test
    fun `administrator can close one hike without closing other listed hikes`() {
        val targetId = create()
        val otherId = create()
        user("admin@example.test", admin = true)
        val adminToken = login("admin@example.test")

        mvc.perform(
            post("/api/admin/triggers/close-hikes/$targetId")
                .header("Authorization", "Bearer $token"),
        ).andExpect(status().isForbidden)

        mvc.perform(
            post("/api/admin/triggers/close-hikes/$targetId")
                .header("Authorization", "Bearer $adminToken"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.selected").value(1))
            .andExpect(jsonPath("$.succeeded").value(1))

        assertEquals(
            "CLOSED",
            db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(targetId)),
        )
        assertEquals(
            "OPEN",
            db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(otherId)),
        )
        mvc.perform(
            post("/api/admin/triggers/send-reminders/$otherId")
                .header("Authorization", "Bearer $adminToken"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.selected").value(0))
    }

    @Test
    fun `signed-in hiker can confirm a spot and the next hiker joins the waitlist`() {
        val hikeId = create()
        db.update("UPDATE hikes SET capacity=1 WHERE id=?", UUID.fromString(hikeId))
        val firstHikerId = user("first-hiker@example.test")
        val firstToken = login("first-hiker@example.test")
        val secondHikerId = user("second-hiker@example.test")
        val secondToken = login("second-hiker@example.test")

        mvc.perform(
            post("/api/hikes/$hikeId/signups")
                .header("Authorization", "Bearer $firstToken"),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.signUpStatus").value("CONFIRMED"))
            .andExpect(jsonPath("$.hikeStatus").value("FULL"))
            .andExpect(jsonPath("$.waitlistPosition").doesNotExist())

        val firstProfileId = db.queryForObject(
            "SELECT id FROM hikers WHERE user_account_id=?",
            UUID::class.java,
            firstHikerId,
        )
        assertEquals(
            "CONFIRMED",
            db.queryForObject(
                "SELECT status FROM hike_signups WHERE hike_id=? AND hiker_id=?",
                String::class.java,
                UUID.fromString(hikeId),
                firstProfileId,
            ),
        )
        assertEquals(
            "FULL",
            db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(hikeId)),
        )
        mvc.perform(
            get("/api/hikes")
                .header("Authorization", "Bearer $firstToken")
                .param("trailName", "Mer Bleue Boardwalk")
                .param("date", day.toString())
                .param("difficulty", "EASY"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].userSignUpStatus").value("CONFIRMED"))
            .andExpect(jsonPath("$[0].isParticipating").value(true))

        mvc.perform(
            post("/api/hikes/$hikeId/signups")
                .header("Authorization", "Bearer $secondToken"),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.signUpStatus").value("WAITLISTED"))
            .andExpect(jsonPath("$.hikeStatus").value("FULL"))
            .andExpect(jsonPath("$.waitlistPosition").value(1))

        val secondProfileId = db.queryForObject(
            "SELECT id FROM hikers WHERE user_account_id=?",
            UUID::class.java,
            secondHikerId,
        )
        assertEquals(
            "WAITLISTED",
            db.queryForObject(
                "SELECT status FROM hike_signups WHERE hike_id=? AND hiker_id=?",
                String::class.java,
                UUID.fromString(hikeId),
                secondProfileId,
            ),
        )
        mvc.perform(
            get("/api/hikes")
                .header("Authorization", "Bearer $secondToken")
                .param("trailName", "Mer Bleue Boardwalk")
                .param("date", day.toString())
                .param("difficulty", "EASY"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].userSignUpStatus").value("WAITLISTED"))
            .andExpect(jsonPath("$[0].userWaitlistPosition").value(1))
    }

    @Test
    fun `hike browse endpoint returns saved hikes with trail details`() {
        val id = create()

        mvc.perform(
            get("/api/hikes")
                .param("trailName", "Mer Bleue Boardwalk")
                .param("date", day.toString())
                .param("difficulty", "EASY"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].trailName").value("Mer Bleue Boardwalk"))
    }

    @Test
    fun `browse excludes hikes after registration deadline before the close scheduler runs`() {
        val hikeId = create()
        db.update(
            "UPDATE hikes SET registration_deadline=? WHERE id=?",
            LocalDateTime.now().minusMinutes(1),
            UUID.fromString(hikeId),
        )

        mvc.perform(get("/api/hikes"))
            .andExpect(status().isOk)
            .andExpect(content().string("[]"))

        assertEquals(
            "OPEN",
            db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(hikeId)),
        )
    }

    @Test
    fun `creates a hike with an organizer selected meeting point`() {
        val request = payload().replace(
            "\"capacity\":12",
            "\"capacity\":12,\"meetingLatitude\":45.412,\"meetingLongitude\":-75.519",
        )

        val response = mvc.perform(
            post("/api/hikes")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request),
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response
            .contentAsString
        val hikeId = mapper.readTree(response).path("id").asText()
        val stored = db.queryForMap(
            "SELECT meeting_latitude, meeting_longitude FROM hikes WHERE id=?",
            UUID.fromString(hikeId),
        )
        assertEquals(45.412, (stored["meeting_latitude"] as Number).toDouble(), 0.000001)
        assertEquals(-75.519, (stored["meeting_longitude"] as Number).toDouble(), 0.000001)

        mvc.perform(
            get("/api/hikes")
                .header("Authorization", "Bearer $token")
                .param("trailName", "Mer Bleue Boardwalk")
                .param("date", day.toString())
                .param("difficulty", "EASY"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(hikeId))
            .andExpect(jsonPath("$[0].meetingLatitude").value(45.412))
            .andExpect(jsonPath("$[0].meetingLongitude").value(-75.519))
    }

    @Test
    fun `rejects invalid meeting point coordinates`() {
        val request = payload().replace(
            "\"capacity\":12",
            "\"capacity\":12,\"meetingLatitude\":95.0,\"meetingLongitude\":-75.519",
        )

        mvc.perform(
            post("/api/hikes")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request),
        )
            .andExpect(status().isBadRequest)
        assertEquals(0, db.queryForObject("SELECT count(*) FROM hikes", Int::class.java))
    }

    @Test
    fun `rejects a sign-up after the registration deadline`() {
        val hikeId = create()
        user("late-hiker@example.test")
        val token = login("late-hiker@example.test")
        db.update(
            "UPDATE hikes SET registration_deadline=? WHERE id=?",
            LocalDateTime.now().minusMinutes(1),
            UUID.fromString(hikeId),
        )

        mvc.perform(
            post("/api/hikes/$hikeId/signups")
                .header("Authorization", "Bearer $token"),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("The registration deadline has passed"))
        assertEquals(
            0,
            db.queryForObject(
                "SELECT count(*) FROM hike_signups WHERE hike_id=?",
                Int::class.java,
                UUID.fromString(hikeId),
            ),
        )
    }

    @Test
    fun `rejects anonymous unqualified and invalid requests without saving`() {
        mvc.perform(post("/api/hikes").contentType(MediaType.APPLICATION_JSON).content(payload())).andExpect(status().isUnauthorized)
        user("hiker@example.test")
        mvc.perform(post("/api/hikes").header("Authorization", "Bearer ${login("hiker@example.test")}")
            .contentType(MediaType.APPLICATION_JSON).content(payload())).andExpect(status().isForbidden)
        mvc.perform(post("/api/hikes").header("Authorization", "Bearer $token")
            .contentType(MediaType.APPLICATION_JSON).content(payload().replace("\"capacity\":12", "\"capacity\":0")))
            .andExpect(status().isBadRequest)
        db.update("UPDATE hikers SET cert_expiry_date=? WHERE user_account_id=?", LocalDate.now(), organizer)
        mvc.perform(post("/api/hikes").header("Authorization", "Bearer $token")
            .contentType(MediaType.APPLICATION_JSON).content(payload())).andExpect(status().isBadRequest)
        assertEquals(0, db.queryForObject("SELECT count(*) FROM hikes", Int::class.java))
    }

    @Test
    fun `other organizer cannot see or cancel the hike`() {
        val id = create()
        user("other@example.test", approved = true)
        val other = login("other@example.test")
        mvc.perform(get("/api/manage/hikes").header("Authorization", "Bearer $other"))
            .andExpect(jsonPath("$.hikes.length()").value(0))
        cancel(id, other, 403)
        assertEquals("OPEN", db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(id)))
    }

    @Test
    fun `cancels both signup states once and retains failed email for retry`() {
        val id = create()
        db.update("DELETE FROM email_outbox")
        listOf("CONFIRMED", "WAITLISTED").forEachIndexed { index, state ->
            val account = user("participant$index@example.test")
            val profile = db.queryForObject("SELECT id FROM hikers WHERE user_account_id=?", UUID::class.java, account)
            db.update("INSERT INTO hike_signups (id,hike_id,hiker_id,joined_at,status) VALUES (?,?,?,CURRENT_TIMESTAMP,?)",
                UUID.randomUUID(), UUID.fromString(id), profile, state)
        }
        doThrow(MailSendException("SMTP unavailable")).`when`(smtp).sendEmail(anyString(), anyString())
        cancel(id, token, 200)
        assertEquals(2, db.queryForObject("SELECT count(*) FROM hike_signups WHERE status='CANCELLED'", Int::class.java))
        assertEquals(2, db.queryForObject("SELECT count(*) FROM email_outbox WHERE content LIKE '%Unsafe weather%'", Int::class.java))
        assertEquals(3, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        outbox.deliverPending()
        assertEquals(3, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        reset(smtp)
        outbox.deliverPending()
        assertEquals(0, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        cancel(id, token, 400)
    }

    @Test
    fun `sign-up commits and queues confirmation and full emails when smtp is unavailable`() {
        val hikeId = create()
        db.update("UPDATE hikes SET capacity=1 WHERE id=?", UUID.fromString(hikeId))
        db.update("DELETE FROM email_outbox")
        user("signup-outbox@example.test")
        val hikerToken = login("signup-outbox@example.test")

        doThrow(MailSendException("SMTP unavailable")).`when`(smtp).sendEmail(anyString(), anyString())

        mvc.perform(
            post("/api/hikes/$hikeId/signups")
                .header("Authorization", "Bearer $hikerToken"),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.signUpStatus").value("CONFIRMED"))
            .andExpect(jsonPath("$.hikeStatus").value("FULL"))

        assertEquals("FULL", db.queryForObject("SELECT status FROM hikes WHERE id=?", String::class.java, UUID.fromString(hikeId)))
        assertEquals(2, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        outbox.deliverPending()
        assertEquals(2, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        reset(smtp)
        outbox.deliverPending()
        assertEquals(0, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
    }

    @Test
    fun `cancel sign-up promotes waitlisted hiker and queues emails when smtp is unavailable`() {
        val body = mvc.perform(
            post("/api/hikes").header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload().replace("\"capacity\":12", "\"capacity\":1")),
        ).andExpect(status().isCreated).andReturn().response.contentAsString
        val hikeId = UUID.fromString(mapper.readTree(body).path("id").asText())

        val confirmedAccount = user("confirmed@example.test")
        val waitlistedAccount = user("waitlisted@example.test")
        val confirmedProfile = db.queryForObject("SELECT id FROM hikers WHERE user_account_id=?", UUID::class.java, confirmedAccount)
        val waitlistedProfile = db.queryForObject("SELECT id FROM hikers WHERE user_account_id=?", UUID::class.java, waitlistedAccount)
        val confirmedSignUpId = UUID.randomUUID()
        val waitlistedSignUpId = UUID.randomUUID()

        db.update("UPDATE hikes SET status='FULL' WHERE id=?", hikeId)
        db.update(
            "INSERT INTO hike_signups (id,hike_id,hiker_id,joined_at,status) VALUES (?,?,?,CURRENT_TIMESTAMP - INTERVAL '2' MINUTE,'CONFIRMED')",
            confirmedSignUpId, hikeId, confirmedProfile,
        )
        db.update(
            "INSERT INTO hike_signups (id,hike_id,hiker_id,joined_at,status) VALUES (?,?,?,CURRENT_TIMESTAMP - INTERVAL '1' MINUTE,'WAITLISTED')",
            waitlistedSignUpId, hikeId, waitlistedProfile,
        )
        db.update("DELETE FROM email_outbox")

        doThrow(MailSendException("SMTP unavailable")).`when`(smtp).sendEmail(anyString(), anyString())
        val confirmedToken = login("confirmed@example.test")

        mvc.perform(
            delete("/api/hikes/$hikeId/signups/$confirmedSignUpId")
                .header("Authorization", "Bearer $confirmedToken"),
        ).andExpect(status().isNoContent)

        assertEquals("CANCELLED", db.queryForObject("SELECT status FROM hike_signups WHERE id=?", String::class.java, confirmedSignUpId))
        assertEquals("CONFIRMED", db.queryForObject("SELECT status FROM hike_signups WHERE id=?", String::class.java, waitlistedSignUpId))
        assertEquals(2, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        assertEquals(
            1,
            db.queryForObject(
                "SELECT count(*) FROM email_outbox WHERE recipient='waitlisted@example.test' AND content LIKE '%Waitlist Promotion%'",
                Int::class.java,
            ),
        )

        outbox.deliverPending()
        assertEquals(2, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
        reset(smtp)
        outbox.deliverPending()
        assertEquals(0, db.queryForObject("SELECT count(*) FROM email_outbox", Int::class.java))
    }

    @Test
    fun `administrator cancels closed hike but cannot cancel one already started`() {
        val id = create()
        user("admin@example.test", admin = true)
        val admin = login("admin@example.test")
        db.update("UPDATE hikes SET status='CLOSED' WHERE id=?", UUID.fromString(id))
        cancel(id, admin, 200)
        val started = create()
        db.update("UPDATE hikes SET start_date=? WHERE id=?", LocalDate.now().minusDays(1).atStartOfDay(), UUID.fromString(started))
        cancel(started, admin, 400)
    }

    private fun payload() = """{"trailId":"$trail","title":"Club hike","description":"A club outing","startDate":"$day","startTime":"10:00","durationMinutes":120,"registrationDeadline":"${day.minusDays(1)}T10:00:00","capacity":12}"""
    private fun create(): String {
        val body = mvc.perform(post("/api/hikes").header("Authorization", "Bearer $token")
            .contentType(MediaType.APPLICATION_JSON).content(payload())).andExpect(status().isCreated).andReturn().response.contentAsString
        return mapper.readTree(body).path("id").asText()
    }
    private fun cancel(id: String, jwt: String, expected: Int) {
        mvc.perform(post("/api/hikes/$id/cancel").header("Authorization", "Bearer $jwt")
            .contentType(MediaType.APPLICATION_JSON).content("""{"reason":"Unsafe weather"}"""))
            .andExpect(status().`is`(expected))
    }
    private fun login(email: String): String {
        val response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("""{"email":"$email","password":"DemoPass123!"}""")).andExpect(status().isOk).andReturn().response.contentAsString
        return mapper.readTree(response).path("token").asText()
    }
    private fun user(email: String, approved: Boolean = false, admin: Boolean = false): UUID {
        val id = UUID.randomUUID()
        db.update("INSERT INTO users (id,email,password_hash,role,enabled) VALUES (?,?,?,?,TRUE)", id, email,
            encoder.encode("DemoPass123!"), if (admin) "ADMINISTRATOR" else "HIKER")
        if (!admin) {
            db.update("""INSERT INTO hikers (id,user_account_id,first_name,last_name,email,phone_number,date_of_birth,skill_level,membership_status,street,city,province,postal_code,emergency_contact_name,emergency_contact_phone)
                VALUES (?,?, 'Demo','Hiker',?,'6135550100','2000-01-01','EXPERT','ACTIVE','1 Test St','Ottawa','ON','K1N 6N5','Contact','6135550101')""", UUID.randomUUID(), id, email)
            if (approved) db.update("UPDATE hikers SET cert_id=?,cert_number='DEMO',cert_issue_date=?,cert_expiry_date=?,cert_organizer_level='EXPERT',organizer_level='EXPERT' WHERE user_account_id=?",
                UUID.randomUUID(), LocalDate.now().minusDays(1), LocalDate.now().plusYears(1), id)
        }
        return id
    }
}

