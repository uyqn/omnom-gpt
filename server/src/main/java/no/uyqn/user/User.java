package no.uyqn.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "users")
class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sub;

    @Generated
    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private Instant createdAt;

    protected User() {}

    public User(String sub) {
        this.sub = sub;
    }

    public Long getId() {
        return id;
    }

    public String getSub() {
        return sub;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
