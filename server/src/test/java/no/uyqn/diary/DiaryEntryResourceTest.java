package no.uyqn.diary;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.common.config.NumberReturnType;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import no.uyqn.TestAccessToken;
import no.uyqn.TestAsAlice;
import no.uyqn.TestJson;
import org.jboss.resteasy.reactive.RestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class DiaryEntryResourceTest {
    private static final RestAssuredConfig CONFIG =
            RestAssuredConfig.config().jsonConfig(JsonConfig.jsonConfig().numberReturnType(NumberReturnType.DOUBLE));

    @Inject
    DiaryEntryRepository repository;

    @TestHTTPEndpoint(DiaryEntryResource.class)
    @TestHTTPResource
    URL entries;

    @TestHTTPResource("api/whoami")
    URL whoami;

    @BeforeEach
    @Transactional
    void setup() {
        repository.deleteAll();
    }

    private TestJson defaultTestJsonBuilder() {
        return TestJson.builder()
                .set("name", "test")
                .set("meal", "SNACK")
                .set("date", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    @Test
    @TestAsAlice
    @DisplayName("Posting 150 g with 200 kcal returns 201 with an id and 200 kcal")
    void postReturnsStoredEntryWithId() {
        given().config(CONFIG)
                .contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder()
                        .set("weight", 150)
                        .set("kcal", 200)
                        .build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("id", greaterThan(0), "kcal", is(200.0));
    }

    @Test
    @TestAsAlice
    @DisplayName("After a 201, the entry can be found in the database by its id")
    void postedEntryIsCommittedBeforeResponse() {
        long id = given().config(CONFIG)
                .contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .extract()
                .jsonPath()
                .getLong("id");
        var entry = repository.findById(id);
        assertThat(entry).isNotNull();
    }

    @Test
    @DisplayName("An entry is stored with the signed-in user's id, even when the body names another user")
    void postIgnoresUserIdInBody() {
        long aliceId = given().auth()
                .oauth2(TestAccessToken.forAlice())
                .when()
                .get(whoami)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("id");
        long bobId = given().auth()
                .oauth2(TestAccessToken.forBob())
                .when()
                .get(whoami)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("id");
        long id = given().auth()
                .oauth2(TestAccessToken.forAlice())
                .config(CONFIG)
                .contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().set("userId", bobId).build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .extract()
                .jsonPath()
                .getLong("id");
        var entry = repository.findById(id);
        assertThat(entry.getUserId()).isEqualTo(aliceId);
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry without protein comes back with protein unknown, not 0")
    void missingProteinStaysUnknown() {
        given().contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("$", hasKey("protein"), "protein", nullValue());
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with protein 0 comes back with protein 0")
    void zeroProteinStaysZero() {
        given().config(CONFIG)
                .contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().set("protein", 0).build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("$", hasKey("protein"), "protein", is(0.0));
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry without an amount is stored")
    void entryWithoutAmountIsStored() {
        given().contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("id", greaterThan(0));
    }

    @Test
    @TestAsAlice
    @DisplayName("A stored entry has source \"MANUAL\"")
    void storedEntryHasManualSource() {
        given().contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("source", is("MANUAL"));
    }

    @Test
    @DisplayName("Posting without a signed-in user is refused with 401")
    void postWithoutUserIsRefused() {
        given().contentType(ContentType.JSON)
                .body(defaultTestJsonBuilder().build())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.UNAUTHORIZED);
    }
}
