-- ChaTop - Exercice 1 - Initialisation MySQL
-- A executer avec un compte administrateur sur une installation neuve.
-- Ne pas rejouer sur une base deja initialisee.

CREATE DATABASE IF NOT EXISTS `chatop_db`
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `chatop_db`;

-- Schema officiel OpenClassrooms (inchange)
CREATE TABLE `USERS` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `email` varchar(255),
  `name` varchar(255),
  `password` varchar(255),
  `created_at` timestamp,
  `updated_at` timestamp
);

CREATE TABLE `RENTALS` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(255),
  `surface` numeric,
  `price` numeric,
  `picture` varchar(255),
  `description` varchar(2000),
  `owner_id` integer NOT NULL,
  `created_at` timestamp,
  `updated_at` timestamp
);

CREATE TABLE `MESSAGES` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `rental_id` integer,
  `user_id` integer,
  `message` varchar(2000),
  `created_at` timestamp,
  `updated_at` timestamp
);

CREATE UNIQUE INDEX `USERS_index` ON `USERS` (`email`);

ALTER TABLE `RENTALS` ADD FOREIGN KEY (`owner_id`) REFERENCES `USERS` (`id`);
ALTER TABLE `MESSAGES` ADD FOREIGN KEY (`user_id`) REFERENCES `USERS` (`id`);
ALTER TABLE `MESSAGES` ADD FOREIGN KEY (`rental_id`) REFERENCES `RENTALS` (`id`);

-- Compte applicatif dedie (MySQL 8.0.46).
-- MySQL genere un mot de passe : le conserver de maniere securisee.
-- Ne pas publier le mot de passe ni le resultat de CREATE USER.
CREATE USER 'chatop_user'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT, INSERT, UPDATE, DELETE ON `chatop_db`.* TO 'chatop_user'@'localhost';

-- Verifications (avec le compte administrateur)
SHOW TABLES;
SHOW GRANTS FOR 'chatop_user'@'localhost';
SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'chatop_db' AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Configuration Spring Boot : variables d'environnement
-- DB_URL=jdbc:mysql://localhost:3306/chatop_db
-- DB_USERNAME=chatop_user
-- DB_PASSWORD : mot de passe du compte applicatif, non fourni ici.
-- spring.jpa.hibernate.ddl-auto=validate
