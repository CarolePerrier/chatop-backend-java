package com.chatop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.chatop.dto.MessageRequest;
import com.chatop.dto.MessageResponse;
import com.chatop.entity.Message;
import com.chatop.entity.Rental;
import com.chatop.entity.User;
import com.chatop.repository.MessageRepository;
import com.chatop.repository.RentalRepository;
import com.chatop.repository.UserRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public MessageService(
            MessageRepository messageRepository,
            RentalRepository rentalRepository,
            UserRepository userRepository) {

        this.messageRepository = messageRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MessageResponse sendMessage(
            MessageRequest request,
            Integer userId) {

        if (!userId.equals(request.userId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Identité de l'expéditeur invalide");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));

        Rental rental = rentalRepository.findById(request.rentalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Location introuvable"));

        Message message = new Message();

        message.setUser(user);
        message.setRental(rental);
        message.setMessage(request.message());

        messageRepository.save(message);

        return new MessageResponse("Message send with success");
    }
}
