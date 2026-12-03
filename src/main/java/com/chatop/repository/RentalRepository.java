package com.chatop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.chatop.entity.Rental;

public interface RentalRepository extends JpaRepository<Rental, Integer> {
}
