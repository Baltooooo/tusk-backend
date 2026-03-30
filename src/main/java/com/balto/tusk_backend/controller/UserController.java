package com.balto.tusk_backend.controller;

import com.balto.tusk_backend.model.*;
import com.balto.tusk_backend.service.MessageService;
import com.balto.tusk_backend.service.UserService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {


    private final UserService userService;
    private final MessageService messageService;

    public UserController(UserService userService, MessageService messageService) {
        this.userService = userService;
        this.messageService = messageService;
    }

    @GetMapping("/")
    public String index() {
        return "Hello World";
    }

    @PostMapping("/auth/register")
    public ResponseEntity<UserModel> register(@RequestBody UserModel user) {
        return new ResponseEntity<>(userService.registerUser(user), HttpStatus.OK);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<String> login(@RequestBody UserLogin login) {
        return new ResponseEntity<>(userService.verifyUser(login), HttpStatus.OK);
    }

    @PostMapping("/auth/recovery")
    public ResponseEntity<String> recovery(@RequestBody String email) throws MessagingException {
        UserModel user = userService.recoverUser(email);
        if(user != null) {
            return new ResponseEntity<>("Recovery link sent to email", HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("auth/recover={tokenString}")
    public ResponseEntity<String> changePassword(@PathVariable String tokenString,
                                                 @RequestBody String newPassword) {
        ResetToken token = userService.validateToken(tokenString, newPassword);
        if(token != null)
            return new ResponseEntity<>("Password changed", HttpStatus.OK);
        else
            return new ResponseEntity<>("Invalid token", HttpStatus.BAD_REQUEST);
    }

    @GetMapping("messages/{receiver}")
    public ResponseEntity<List<Message>> messagesWith(@PathVariable String receiver, Authentication auth) {
        String sender = auth.getName();
        List<Message> dms = messageService.getMessages(sender, receiver);
        if(dms != null)
            return new ResponseEntity<>(dms, HttpStatus.OK);
        else
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/send/")
    public ResponseEntity<String> sendMessage(@RequestBody MessageRequest request, Authentication auth) {
        String sender = auth.getName();
        messageService.sendMessage(sender, request);
        return new ResponseEntity<>("Message sent", HttpStatus.OK);
    }
}
