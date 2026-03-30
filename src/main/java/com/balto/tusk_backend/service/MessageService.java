package com.balto.tusk_backend.service;

import com.balto.tusk_backend.model.Message;
import com.balto.tusk_backend.model.MessageRequest;
import com.balto.tusk_backend.model.UserModel;
import com.balto.tusk_backend.repo.MessageRepository;
import com.balto.tusk_backend.repo.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final UserRepository userRepo;
    private final MessageRepository messageRepo;

    public MessageService(UserRepository userRepo, MessageRepository messageRepo) {
        this.userRepo = userRepo;
        this.messageRepo = messageRepo;
    }

    public void sendMessage(String sender, MessageRequest request) {
        Message message = new Message();
        message.setSender(userRepo.findByUsername(sender).orElse(null));
        message.setReceiver(userRepo.findByUsername(request.getReceiver()).orElse(null));
        message.setText(request.getMessage());
        messageRepo.save(message);
    }

    public List<Message> getMessages(String sender, String receiver) {
        UserModel from = userRepo.findByUsername(sender).orElse(null);
        UserModel to = userRepo.findByUsername(receiver).orElse(null);

        if (from == null || to == null)
            return null;

        return messageRepo.findBySenderAndReceiver(from, to);
    }
}
