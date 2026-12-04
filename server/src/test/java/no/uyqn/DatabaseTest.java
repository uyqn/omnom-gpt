package no.uyqn;

import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class DatabaseTest {
    @Inject
    DataSource dataSource;

    @Test
    @DisplayName("Is a real PostgreSQL database")
    void isRealPostgres() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT version()"); ) {
            result.next();
            assertThat(result.getString(1)).contains("PostgreSQL");
        }
    }

    @Test
    @DisplayName("Database responds to SELECT 1 query")
    void simpleQueryTest() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT 1"); ) {
            result.next();
            assertThat(result.getInt(1)).isEqualTo(0);
        }
    }
}
