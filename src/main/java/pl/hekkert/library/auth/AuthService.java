package pl.hekkert.library.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.hekkert.library.auth.dto.SessionResponse;
import pl.hekkert.library.exception.BadRequestException;
import pl.hekkert.library.security.UserAccessToken;
import pl.hekkert.library.user.User;
import pl.hekkert.library.user.UserRepository;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserAccessToken userAccessToken;

    @Autowired
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            UserAccessToken userAccessToken
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userAccessToken = userAccessToken;
    }


    public void createUser(String username, String password) {
        if (userRepository.existsByUsername(username)){
            throw new BadRequestException("Username already exists");
        }

        User user = new User();
        user.setUsername(username);
        String encodedPassword = passwordEncoder.encode(password);
        log.info("Encoded password: {}", encodedPassword);
        user.setPasswordHash(encodedPassword);
        userRepository.save(user);
    }

    public SessionResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadRequestException("Invalid username or password");
        }

        var tokenData = userAccessToken.generateAccessToken(user.getId());
        return new SessionResponse(tokenData.getFirst(), tokenData.getSecond().getTime());
    }

    @Transactional
    public void deleteUserByUsername(String username) {
        userRepository.deleteByUsername(username);
    }
}
