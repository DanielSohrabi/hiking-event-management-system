package seg3102.carhms.infrastructure.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.core.io.DefaultResourceLoader
import seg3102.carhms.contracts.testStubs.repositories.TrailRepositoryStub
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

class NccTrailDataLoaderTest {

    @Test
    fun `loads valid bundled trail records without duplicating them on restart`() {
        val repository = TrailRepositoryStub()
        val loader = NccTrailDataLoader(
            repository,
            JsonMapper.builder().build(),
            DefaultResourceLoader(),
            "classpath:data/ncc-trails.json"
        )
        val args = DefaultApplicationArguments()

        loader.run(args)
        loader.run(args)

        val trails = repository.findAll()
        assertEquals(13, trails.size)
        assertEquals(trails.size, trails.map { it.id }.toSet().size)
        assertTrue(trails.all { it.id != UUID(0, 0) })
    }
}
