package no.uyqn.user;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import no.uyqn.TestAsAlice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserRepositoryTest {
    @Inject
    UserRepository userRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Saving duplicate sub throws")
    void duplicateSubThrows() {
        QuarkusTransaction.requiringNew().run(() -> userRepository.persist(new User(TestAsAlice.SUB)));
        assertThatThrownBy(() ->
                        QuarkusTransaction.requiringNew().run(() -> userRepository.persist(new User(TestAsAlice.SUB))))
                .isInstanceOf(PersistenceException.class)
                .rootCause()
                .hasMessageContaining("users_sub_key");
    }
}
