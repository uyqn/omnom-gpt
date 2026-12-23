package no.uyqn.diary;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.common.config.NumberReturnType;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import no.uyqn.TestAccessToken;
import no.uyqn.TestAsAlice;
import no.uyqn.TestJson;
import org.jboss.resteasy.reactive.RestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    private static class GivenBody {
        final TestJson builder = TestJson.builder();

        private GivenBody() {}

        GivenBody set(String key, Object value) {
            builder.set(key, value);
            return this;
        }

        GivenBody name(String name) {
            builder.set("name", name);
            return this;
        }

        GivenBody meal(String meal) {
            builder.set("meal", meal);
            return this;
        }

        GivenBody weight(double weight) {
            builder.set("weight", weight);
            return this;
        }

        GivenBody kcal(double kcal) {
            builder.set("kcal", kcal);
            return this;
        }

        GivenBody protein(double protein) {
            builder.set("protein", protein);
            return this;
        }

        GivenBody carbohydrate(double carbohydrate) {
            builder.set("carbohydrate", carbohydrate);
            return this;
        }

        GivenBody fat(double fat) {
            builder.set("fat", fat);
            return this;
        }

        GivenBody date(String date) {
            builder.set("date", date);
            return this;
        }

        RequestSpecification when() {
            return given().config(CONFIG)
                    .contentType(ContentType.JSON)
                    .body(builder.build())
                    .when();
        }

        static GivenBody builder() {
            return new GivenBody();
        }
    }

    private static class GivenDefaultBody {
        static GivenBody builder() {
            return GivenBody.builder()
                    .name("Test")
                    .meal("SNACK")
                    .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    @Test
    @TestAsAlice
    @DisplayName("Posting an entry returns 201 with an id and the same values that were sent")
    void postReturnsStoredEntryWithId() {
        GivenBody.builder()
                .name("Test")
                .meal("SNACK")
                .date(LocalDate.of(2026, 12, 22).format(DateTimeFormatter.ISO_LOCAL_DATE))
                .weight(150)
                .kcal(200)
                .protein(201)
                .carbohydrate(202)
                .fat(203)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body(
                        "id",
                        greaterThan(0),
                        "name",
                        is("Test"),
                        "meal",
                        is("SNACK"),
                        "date",
                        is("2026-12-22"),
                        "weight",
                        is(150.0),
                        "kcal",
                        is(200.0),
                        "protein",
                        is(201.0),
                        "carbohydrate",
                        is(202.0),
                        "fat",
                        is(203.0));
    }

    @Test
    @TestAsAlice
    @DisplayName("After a 201, the entry can be found in the database by its id")
    void postedEntryIsCommittedBeforeResponse() {
        long id = GivenDefaultBody.builder()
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
                .body(TestJson.builder()
                        .set("name", "Test")
                        .set("meal", "SNACK")
                        .set("date", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                        .set("userId", bobId)
                        .build())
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

    @ParameterizedTest
    @TestAsAlice
    @ValueSource(strings = {"weight", "kcal", "protein", "carbohydrate", "fat"})
    @DisplayName("An optional field that is left out comes back as unknown, not 0")
    void missingOptionalFieldStaysUnknown(String field) {
        GivenDefaultBody.builder()
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("$", hasKey(field), field, nullValue());
    }

    @ParameterizedTest
    @TestAsAlice
    @ValueSource(strings = {"kcal", "protein", "carbohydrate", "fat"})
    @DisplayName("An entry with nutritional value 0 comes back as 0")
    void zeroNutritionStaysZero(String nutrition) {
        GivenDefaultBody.builder()
                .set(nutrition, 0)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED)
                .and()
                .body("$", hasKey(nutrition), nutrition, is(0.0));
    }

    @Test
    @TestAsAlice
    @DisplayName("A stored entry has source \"MANUAL\"")
    void storedEntryHasManualSource() {
        GivenDefaultBody.builder()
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
        GivenDefaultBody.builder().when().post(entries).then().statusCode(RestResponse.StatusCode.UNAUTHORIZED);
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with weight 0 is refused with 400, and nothing is stored")
    void zeroWeightIsRefused() {
        GivenDefaultBody.builder()
                .weight(0)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @ParameterizedTest
    @TestAsAlice
    @ValueSource(strings = {"weight", "kcal", "protein", "carbohydrate", "fat"})
    @DisplayName("Negative value is refused with 400, and nothing is stored")
    void negativeValueIsRefused(String field) {
        GivenDefaultBody.builder()
                .set(field, -0.1)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @ParameterizedTest
    @TestAsAlice
    @ValueSource(strings = {"weight", "kcal", "protein", "carbohydrate", "fat"})
    @DisplayName("Infinity as value is refused with 400, and nothing is stored")
    void infinityIsRefused(String field) {
        GivenDefaultBody.builder()
                .set(field, Double.POSITIVE_INFINITY)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @ParameterizedTest
    @TestAsAlice
    @ValueSource(strings = {"weight", "kcal", "protein", "carbohydrate", "fat"})
    @DisplayName("Not a number value is refused with 400, and nothing is stored")
    void naNIsRefused(String field) {
        GivenDefaultBody.builder()
                .set(field, Double.NaN)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @ParameterizedTest
    @TestAsAlice
    @CsvSource({"weight, 10000.1", "kcal, 100000.1", "protein, 10000.1", "carbohydrate, 10000.1", "fat, 10000.1"})
    @DisplayName("An entry with a field above a limit is refused with 400, and nothing is stored")
    void valueAboveLimitIsRefused(String field, double value) {
        GivenDefaultBody.builder()
                .set(field, value)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @ParameterizedTest
    @TestAsAlice
    @CsvSource({"weight, 10000", "kcal, 100000", "protein, 10000", "carbohydrate, 10000", "fat, 10000"})
    @DisplayName("An entry with a field at a limit is created with 201, and is stored")
    void valueAtLimitIsCreated(String field, double value) {
        GivenDefaultBody.builder()
                .set(field, value)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED);
        assertThat(repository.findAll().count()).isOne();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry without a name is refused with 400, and nothing is stored")
    void missingNameIsRefused() {
        GivenBody.builder()
                .meal("SNACK")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with a blank name is refused with 400, and nothing is stored")
    void blankNameIsRefused() {
        GivenBody.builder()
                .name(" ")
                .meal("SNACK")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with a name of 255 characters is created with 201, and is stored")
    void nameAtLimitIsCreated() {
        GivenBody.builder()
                .name("a".repeat(255))
                .meal("SNACK")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.CREATED);
        assertThat(repository.findAll().count()).isOne();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with a name of 256 characters is refused with 400, and nothing is stored")
    void nameAboveLimitIsRefused() {
        GivenBody.builder()
                .name("a".repeat(256))
                .meal("SNACK")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry without a meal is refused with 400, and nothing is stored")
    void missingMealIsRefused() {
        GivenBody.builder()
                .name("test")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry with a meal that does not exist is refused with 400 and a message that names the meal, and"
            + " nothing is stored")
    void unknownMealIsRefused() {
        GivenBody.builder()
                .name("test")
                .meal("DOES_NOT_EXIST")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST)
                .and()
                .body("violations", hasSize(1), "violations[0].field", is("meal"));
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("A numeric meal is refused with 400 and a message that names the meal, and nothing is stored")
    void numericMealIsRefused() {
        GivenBody.builder()
                .name("Test")
                .date(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .set("meal", 1)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST)
                .and()
                .body("violations", hasSize(1), "violations[0].field", is("meal"));
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("A badly formatted date is refused with 400 and a message that names the date, and nothing is stored")
    void badlyFormattedDateIsRefused() {
        GivenBody.builder()
                .name("Test")
                .meal("SNACK")
                .date("22.12.2026")
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST)
                .and()
                .body("violations", hasSize(1), "violations[0].field", is("date"));
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("A numeric date is refused with 400 and a message that names the date, and nothing is stored")
    void numericDateIsRefused() {
        GivenBody.builder()
                .name("Test")
                .meal("SNACK")
                .set("date", 1)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST)
                .and()
                .body("violations", hasSize(1), "violations[0].field", is("date"));
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("A list as body is refused with 400, and nothing is stored")
    void listBodyIsRefused() {
        given().contentType(ContentType.JSON)
                .body(Collections.emptyList())
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("Empty body is refused with 400, and nothing is stored")
    void emptyBodyIsRefused() {
        given().contentType(ContentType.JSON)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("An entry without a date is refused with 400, and nothing is stored")
    void missingDateIsRefused() {
        GivenBody.builder()
                .name("test")
                .meal("SNACK")
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST);
        assertThat(repository.findAll().count()).isZero();
    }

    @Test
    @TestAsAlice
    @DisplayName("A refused entry gets a message that names the field that is wrong")
    void refusalNamesTheWrongField() {
        GivenDefaultBody.builder()
                .weight(10000.1)
                .when()
                .post(entries)
                .then()
                .statusCode(RestResponse.StatusCode.BAD_REQUEST)
                .and()
                .body("violations", hasSize(1), "violations[0].field", is("weight"));
    }
}
