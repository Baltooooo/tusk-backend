package com.balto.tusk_backend.repo;

import com.balto.tusk_backend.model.Message;
import com.balto.tusk_backend.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findBySenderAndReceiver(UserModel sender, UserModel receiver);
}
