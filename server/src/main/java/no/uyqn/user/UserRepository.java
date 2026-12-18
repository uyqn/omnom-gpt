package no.uyqn.user;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
class UserRepository implements PanacheRepositoryBase<User, Long> {
    Optional<User> findBySub(String sub) {
        return find("sub", sub).firstResultOptional();
    }

    void insertOnConflictBySub(String sub) {
        getEntityManager()
                .createNativeQuery("""
                    INSERT INTO users (sub)
                    VALUES (:sub)
                    ON CONFLICT (sub) DO NOTHING
                    """)
                .setParameter("sub", sub)
                .asStatement()
                .execute();
    }
}
