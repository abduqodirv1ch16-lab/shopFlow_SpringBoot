package uz.pdp;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import uz.pdp.entity.User;
import uz.pdp.enums.Role;
import uz.pdp.exception.BadRequestException;
import uz.pdp.mapper.UserMapper;
import uz.pdp.repo.UserRepo;
import uz.pdp.security.CustomUserDetailsService;
import uz.pdp.security.JwtAuthenticationFilter;
import uz.pdp.security.JwtService;
import uz.pdp.service.impl.UserServiceImpl;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountTest {
    private final UserRepo repo = mock(UserRepo.class);
    private final JwtService jwt = new JwtService();
    private final User user = User.builder().id(42L).email("old@example.com")
            .role(Role.USER).password("encoded").build();

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(boolean active) throws Exception {
        ReflectionTestUtils.setField(jwt, "secretKey", Base64.getEncoder().encodeToString(new byte[64]));
        ReflectionTestUtils.setField(jwt, "jwtExpiration", 60000L);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwt.generateToken(user));
        user.setEmail("new@example.com");
        user.setActive(active);
        when(repo.findById(42L)).thenReturn(Optional.of(user));
        var filter = new JwtAuthenticationFilter(repo, jwt, new CustomUserDetailsService(repo));
        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> {});
    }

    @Test
    void profileUsesStableIdAndChecksCurrentPassword() throws Exception {
        authenticate(true);
        var service = new UserServiceImpl(repo, new UserMapper(), mock(PasswordEncoder.class));
        assertSame(user, service.getCurrentAuthenticatedUser());
        assertThrows(BadRequestException.class, () ->
                service.updateMyProfile(null, null, null, null, null, "replacement"));
        assertEquals("encoded", user.getPassword());
    }

    @Test
    void disabledAccountCannotUseExistingToken() throws Exception {
        authenticate(false);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
