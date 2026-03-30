package com.balto.tusk_backend.service;


import com.balto.tusk_backend.model.ResetToken;
import com.balto.tusk_backend.model.UserLogin;
import com.balto.tusk_backend.model.UserModel;
import com.balto.tusk_backend.repo.ResetTokenRepository;
import com.balto.tusk_backend.repo.UserRepository;
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserService {

    private final ResetTokenRepository resetTokenRepo;
    private final UserRepository userRepo;
    private final AuthenticationManager authManager;
    private final JWTService jwtService;
    private final MailService mailService;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public UserService(ResetTokenRepository resetTokenRepo, UserRepository userRepo, AuthenticationManager authManager, JWTService jwtService, MailService mailService) {
        this.resetTokenRepo = resetTokenRepo;
        this.userRepo = userRepo;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.mailService = mailService;
    }

    public UserModel registerUser(UserModel user) {
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    public String verifyUser(UserLogin user) {

        Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(user.getLogin(), user.getPassword()));

        if(auth.isAuthenticated()) {
            String username = userRepo.findByUsernameOrEmail(user.getLogin(), user.getLogin()).get().getUsername();
            return "Welcome " + username + "\n" +
                    "Your JWT Token is: " + jwtService.generateToken(username);
        }
        return "Fail";
    }

    public UserModel recoverUser(String email) throws MessagingException {
        UserModel user = userRepo.findByEmail(email).orElse(null);
        if(user != null) {
            ResetToken token = new ResetToken(user);
            resetTokenRepo.save(token);
            mailService.sendMail(user.getEmail(), "Password Recovery", "Put this shit in postman: localhost:8080/auth/recover=" + token.getToken() + "\n" +
                                                                                    "You have till " + token.getExpiryDate());
        }
        return user;
    }

    public ResetToken validateToken(String token, String newPassword) {
        ResetToken userToken = resetTokenRepo.findByToken(token).orElse(null);

        if(userToken != null && !(userToken.getExpiryDate().before(new Date()))) {
            userToken.getUser().setPassword(encoder.encode(newPassword));
            userRepo.save(userToken.getUser());
        }

        return userToken;
    }
}
