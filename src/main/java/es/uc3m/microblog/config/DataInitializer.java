import es.uc3m.microblog.model.User;
import es.uc3m.microblog.model.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository) {
        return args -> {
            User user1 = new User();
            user1.setName("Ramón");
            user1.setEmail("ramon@example.com");
            user1.setPassword("1234");
            user1.setDescription("Powerlifter");
            
            User user2 = new User();
            user2.setName("María");
            user2.setEmail("maria@example.com");
            user2.setPassword("5678");
            user2.setDescription("Enfermera");

            userRepository.save(user1);
            userRepository.save(user2);
        };
    }
}


