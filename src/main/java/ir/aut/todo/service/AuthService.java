package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.UserRepository;

/** User stories 1 to 3: register, log in and log out. */
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final Session session;

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher, Session session) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.session = session;
    }

    public void register(String rawUsername, String rawPassword) {
        Username username = new Username(rawUsername);
        Password password = new Password(rawPassword);
        if (userRepository.findByUsername(username).isPresent()) {
            throw new OperationRejectedException("این نام کاربری قبلاً ثبت شده است.");
        }
        userRepository.save(new User(userRepository.nextId(), username, passwordHasher.hash(password)));
    }

    public void login(String rawUsername, String rawPassword) {
        User user = userRepository.findByUsername(new Username(rawUsername))
                .filter(found -> passwordHasher.matches(rawPassword, found.passwordHash()))
                .orElseThrow(() -> new AuthenticationException("نام کاربری یا رمز عبور نادرست است."));
        session.start(user);
    }

    public void logout() {
        session.end();
    }

    public boolean isLoggedIn() {
        return session.isActive();
    }

    public String currentUsername() {
        return session.require().username().value();
    }
}
