package org.springframework.samples.petclinic

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment
import org.springframework.http.MediaType
import org.springframework.samples.petclinic.vet.VetRepository
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class PetclinicIntegrationTests(private val vets: VetRepository, private val client: RestTestClient) {

    @Test
    fun testFindAll() {
        assertThat(vets.findAll()).isNotEmpty
        assertThat(vets.findAll()).isNotEmpty // served from cache
    }

    @Test
    fun testOwnerDetails() {
        client.get().uri("/owners/1")
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .value { body ->
                assertThat(body).contains("George Franklin")
                assertThat(body).contains("110 W. Liberty St.")
                assertThat(body).contains("Madison")
                assertThat(body).contains("6085551023")
                assertThat(body).contains("Leo")
            }
    }

    @Test
    fun testOwnersList() {
        client.get().uri("/owners?lastName=")
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .value { body ->
                assertThat(body).contains("George Franklin")
                assertThat(body).contains("Betty Davis")
            }
    }

    @Test
    fun testErrorPage() {
        client.get().uri("/oups")
            .accept(MediaType.TEXT_HTML)
            .exchange()
            .expectStatus().is5xxServerError
            .expectBody<String>()
            .value { body ->
                assertThat(body).contains("Something happened...")
            }
    }
}
