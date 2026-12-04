package com.chatop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chatop.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Integer> {

}
