package az.onlinestore.user;

import az.onlinestore.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThatThrownBy;


@Import(TestcontainersConfiguration.class)
@DataJpaTest
class UserRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private UserRepository userRepository;

    @Test
    void save_shouldThrow_whenEmailDiffersOnlyByCase(){
        User user = new User("mehemmed1","baloglanov1","test@example.com");
        userRepository.save(user);

        User user1 = new User("mehemmed2","baloglanov2","TEST@example.com");
        assertThatThrownBy(()->userRepository.save(user1)).isInstanceOf(DataIntegrityViolationException.class);
    }
}