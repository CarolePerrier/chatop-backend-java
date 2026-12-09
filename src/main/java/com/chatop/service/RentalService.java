package com.chatop.service;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.chatop.dto.MessageResponse;
import com.chatop.dto.RentalRequest;
import com.chatop.dto.RentalResponse;
import com.chatop.dto.RentalsResponse;
import com.chatop.entity.Rental;
import com.chatop.entity.User;
import com.chatop.exception.ForbiddenOperationException;
import com.chatop.exception.ResourceNotFoundException;
import com.chatop.mapper.RentalMapper;
import com.chatop.repository.RentalRepository;
import com.chatop.repository.UserRepository;

@Service
@Transactional
public class RentalService {

        private static final Logger LOGGER = LoggerFactory.getLogger(RentalService.class);

        private final RentalRepository rentalRepository;
        private final UserRepository userRepository;
        private final FileStorageService fileStorageService;
        private final RentalMapper rentalMapper;

        public RentalService(
                        RentalRepository rentalRepository,
                        UserRepository userRepository,
                        FileStorageService fileStorageService,
                        RentalMapper rentalMapper) {

                this.rentalRepository = rentalRepository;
                this.userRepository = userRepository;
                this.fileStorageService = fileStorageService;
                this.rentalMapper = rentalMapper;
        }

        @Transactional(readOnly = true)
        public RentalsResponse getAllRentals() {

                List<RentalResponse> rentals = rentalRepository.findAll()
                                .stream()
                                .map(rentalMapper::toResponse)
                                .toList();

                LOGGER.debug("Liste des locations récupérée : count={}", rentals.size());

                return new RentalsResponse(rentals);
        }

        @Transactional(readOnly = true)
        public RentalResponse getRentalById(Integer id) {

                LOGGER.debug("Consultation d'une location : rentalId={}", id);

                Rental rental = rentalRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Location introuvable"));

                return rentalMapper.toResponse(rental);
        }

        public MessageResponse createRental(
                        RentalRequest request,
                        MultipartFile picture,
                        Integer userId) {

                User owner = userRepository.findById(userId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Utilisateur introuvable"));

                String filename = fileStorageService.store(picture);
                registerImageRollback(filename);

                Rental rental = rentalMapper.toEntity(request);
                rental.setPicture("/uploads/" + filename);
                rental.setOwner(owner);

                Rental savedRental = rentalRepository.save(rental);

                LOGGER.info("Création de location traitée : rentalId={}, userId={}",
                                savedRental.getId(), userId);

                return new MessageResponse("Rental created !");
        }

        public MessageResponse updateRental(
                        Integer id,
                        RentalRequest request,
                        Integer userId) {

                Rental rental = rentalRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Location introuvable"));

                if (userId == null || !Objects.equals(rental.getOwner().getId(), userId)) {

                        LOGGER.warn("Modification de location refusée : rentalId={}, userId={}",
                                        id, userId);

                        throw new ForbiddenOperationException(
                                        "Vous n'êtes pas le propriétaire de cette location");
                }

                rentalMapper.updateEntity(request, rental);

                rentalRepository.save(rental);

                LOGGER.info("Modification de location traitée : rentalId={}, userId={}",
                                id, userId);

                return new MessageResponse("Rental updated !");
        }

        private void registerImageRollback(String filename) {

                TransactionSynchronizationManager.registerSynchronization(
                                new TransactionSynchronization() {

                                        @Override
                                        public void afterCompletion(int status) {

                                                if (status == STATUS_ROLLED_BACK) {
                                                        fileStorageService.delete(filename);
                                                }
                                        }
                                });
        }

}
