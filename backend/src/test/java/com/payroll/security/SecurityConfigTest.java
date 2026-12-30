package com.payroll.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payroll.model.AppUser;
import com.payroll.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {
    @Mock
    AppUserRepository users;

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void loadsUserDetailsFromRepository() {
        when(users.findByUsername("admin")).thenReturn(
                java.util.Optional.of(new AppUser("admin", "encoded", "ADMIN")));

        var details = config.userDetailsService(users).loadUserByUsername("admin");

        assertThat(details.getUsername()).isEqualTo("admin");
        assertThat(details.getPassword()).isEqualTo("encoded");
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
        assertThatThrownBy(() -> config.userDetailsService(users).loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void configuresPasswordEncoderAndAuthenticationProvider() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder.matches("password", encoder.encode("password"))).isTrue();
        assertThat(config.authenticationProvider(config.userDetailsService(users), encoder)).isNotNull();
    }

    @Test
    void initializesOnlyMissingAdminAndRejectsInvalidConfiguration() throws Exception {
        PasswordEncoder encoder = config.passwordEncoder();
        when(users.findByUsername("admin")).thenReturn(java.util.Optional.empty());
        config.initializeAdmin(users, encoder, "admin", "a-very-long-password").run();
        verify(users).save(any(AppUser.class));

        when(users.findByUsername("admin")).thenReturn(
                java.util.Optional.of(new AppUser("admin", "encoded", "ADMIN")));
        config.initializeAdmin(users, encoder, "admin", "a-very-long-password").run();
        verify(users, times(1)).save(any(AppUser.class));

        assertThatThrownBy(() -> config.initializeAdmin(users, encoder, "", "short").run())
                .isInstanceOf(IllegalStateException.class);
    }
}
