package no.uyqn.user;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class UserService {
    private final JsonWebToken jwt;
    private final UserRepository userRepository;

    public UserService(JsonWebToken jwt, UserRepository userRepository) {
        this.jwt = jwt;
        this.userRepository = userRepository;
    }

    @Transactional
    public CurrentUser currentUser() {
        var sub = jwt.<String>getClaim("sub");
        return userRepository
                .findBySub(sub)
                .or(() -> {
                    userRepository.insertOnConflictBySub(sub);
                    return userRepository.findBySub(sub);
                })
                .map(user ->
                        new CurrentUser(user.getId(), jwt.<String>claim("name").orElse("")))
                .orElseThrow(() -> new IllegalStateException("No user found with sub " + sub));
    }
}
