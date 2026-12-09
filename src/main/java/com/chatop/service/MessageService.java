package com.chatop.service;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatop.dto.MessageRequest;
import com.chatop.dto.MessageResponse;
import com.chatop.entity.Message;
import com.chatop.entity.Rental;
import com.chatop.entity.User;
import com.chatop.exception.ForbiddenOperationException;
import com.chatop.exception.ResourceNotFoundException;
import com.chatop.repository.MessageRepository;
import com.chatop.repository.RentalRepository;
import com.chatop.repository.UserRepository;

@Service
@Transactional
public class MessageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageService.class);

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

    public MessageResponse sendMessage(
            MessageRequest request,
            Integer userId) {

        if (userId == null || !Objects.equals(userId, request.userId())) {

            LOGGER.warn("Envoi de message refusé : identité de l'expéditeur invalide, userId={}",
                    userId);

            throw new ForbiddenOperationException(
                "Identité de l'expéditeur invalide");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable"));

        Rental rental = rentalRepository.findById(request.rentalId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Location introuvable"));

        Message message = new Message();

        message.setUser(user);
        message.setRental(rental);
        message.setMessage(request.message());

        Message savedMessage = messageRepository.save(message);

        LOGGER.info("Envoi de message traité : messageId={}, rentalId={}, userId={}",
                savedMessage.getId(), request.rentalId(), userId);

        return new MessageResponse("Message send with success");
    }
}
