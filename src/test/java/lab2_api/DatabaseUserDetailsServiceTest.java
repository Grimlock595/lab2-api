package lab2_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import lab2_api.repository.UserRepository;
import lab2_api.service.DatabaseUserDetailsService;

@SpringBootTest
class DatabaseUserDetailsServiceTest {

    @Autowired
    private DatabaseUserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void mapsExistingAdminFromPostgres() {
        var storedAdmin = userRepository.findAll().stream()
        .filter(user -> "ADMIN".equals(user.getRole()))
        .findFirst()
        .orElseThrow();

        var details = userDetailsService.loadUserByUsername(storedAdmin.getUsername());

        assertEquals(storedAdmin.getUsername(), details.getUsername());
        assertEquals(storedAdmin.isEnabled(), details.isEnabled());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
    }
}