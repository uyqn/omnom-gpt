package no.uyqn.diary;

import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.LocalDate;
import no.uyqn.TestAsAlice;
import no.uyqn.user.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@QuarkusTest
class DiaryEntryRepositoryTest {
    @Inject
    UserService userService;

    @Inject
    DiaryEntryRepository repository;

    @TestAsAlice
    @TestTransaction
    @ParameterizedTest
    @EnumSource(Meal.class)
    @DisplayName("A stored entry comes back from the database with the same meal")
    void mealRoundTrip(Meal meal) {
        var newEntry = new DiaryEntry(userService.currentUser().id());
        newEntry.setName("Meal: " + meal);
        newEntry.setMeal(meal);
        newEntry.setSource(EntrySource.MANUAL);
        newEntry.setDate(LocalDate.now());

        repository.persist(newEntry);
        var entityManager = repository.getEntityManager();
        entityManager.flush();
        entityManager.clear();

        var byId = repository.findById(newEntry.getId());
        assertThat(byId.getMeal()).isEqualTo(meal);
    }
}
