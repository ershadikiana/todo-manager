package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class AuthServiceTest {

    private final UserRepository users = new InMemoryUserRepository();
    private final AuthService service = new AuthService(users, new Pbkdf2PasswordHasher(), new Session());

    @Test
    public void registrationStoresOnlyASaltedHash() {
        service.register("sara", "password1");
        service.register("reza", "password1");
        String saraHash = users.findByUsername(new Username("sara")).orElseThrow().passwordHash().value();
        String rezaHash = users.findByUsername(new Username("reza")).orElseThrow().passwordHash().value();
        assertFalse(saraHash.contains("password1"));
        assertNotEquals(saraHash, rezaHash);
        assertFalse(service.isLoggedIn());
    }

    @Test
    public void usernameIsUniqueAfterTrimming() {
        service.register("sara", "password1");
        assertThrows(OperationRejectedException.class, () -> service.register(" sara ", "password2"));
    }

    @Test
    public void rejectedRegistrationStoresNothing() {
        assertThrows(ValidationException.class, () -> service.register("sara", "short"));
        assertTrue(users.findByUsername(new Username("sara")).isEmpty());
    }

    @Test
    public void wrongUsernameAndWrongPasswordGiveTheSameMessage() {
        service.register("sara", "password1");
        String wrongPassword = assertThrows(AuthenticationException.class,
                () -> service.login("sara", "password2")).getMessage();
        String wrongUsername = assertThrows(AuthenticationException.class,
                () -> service.login("reza", "password1")).getMessage();
        assertEquals(wrongPassword, wrongUsername);
        assertFalse(service.isLoggedIn());
    }

    @Test
    public void loginAndLogoutChangeTheSession() {
        service.register("sara", "password1");
        service.login("sara", "password1");
        assertEquals("sara", service.currentUsername());
        service.logout();
        assertFalse(service.isLoggedIn());
    }
}
