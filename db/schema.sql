-- =====================================================================
-- MovieVault - Database Schema
-- Author : Utsarga Chaulagain (24046662)
-- Module : CS5003NI Data Structures and Specialist Programming
-- =====================================================================

DROP DATABASE IF EXISTS `movievault`;
CREATE DATABASE `movievault`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE `movievault`;

-- users : admin + member accounts
CREATE TABLE `users` (
  `id`              INT           NOT NULL AUTO_INCREMENT,
  `full_name`       VARCHAR(100)  NOT NULL,
  `email`           VARCHAR(150)  NOT NULL,
  `password_hash`   VARCHAR(100)  NOT NULL,
  `role`            ENUM('admin', 'user') NOT NULL DEFAULT 'user',
  `failed_attempts` INT           NOT NULL DEFAULT 0,
  `locked_until`    DATETIME      NULL,
  `reset_token`     VARCHAR(100)  NULL,
  `reset_expires`   DATETIME      NULL,
  `created_at`      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_email` (`email`)
) ENGINE=InnoDB;

-- movies : the catalogue admins maintain
CREATE TABLE `movies` (
  `id`            INT           NOT NULL AUTO_INCREMENT,
  `title`         VARCHAR(200)  NOT NULL,
  `genre`         VARCHAR(60)   NOT NULL,
  `release_year`  INT           NOT NULL,
  `rating`        DECIMAL(3,1)  NOT NULL DEFAULT 0.0,
  `description`   TEXT          NULL,
  `created_at`    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_movies_title` (`title`),
  INDEX `idx_movies_genre` (`genre`),
  INDEX `idx_movies_year`  (`release_year`)
) ENGINE=InnoDB;

-- watchlist : per-user watch tracking with status enum
CREATE TABLE `watchlist` (
  `id`         INT         NOT NULL AUTO_INCREMENT,
  `user_id`    INT         NOT NULL,
  `movie_id`   INT         NOT NULL,
  `status`     ENUM('Not Watched', 'Watching', 'Completed') NOT NULL DEFAULT 'Not Watched',
  `added_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
                           ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_user_movie` (`user_id`, `movie_id`),
  CONSTRAINT `fk_wl_user`
    FOREIGN KEY (`user_id`)  REFERENCES `users`(`id`)  ON DELETE CASCADE,
  CONSTRAINT `fk_wl_movie`
    FOREIGN KEY (`movie_id`) REFERENCES `movies`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- SEED DATA
-- Admin login  : admin@movievault.local  /  Admin@123
-- =====================================================================
INSERT INTO `users` (`full_name`, `email`, `password_hash`, `role`) VALUES
  ('MovieVault Admin',
   'admin@movievault.local',
   'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7',
   'admin');

INSERT INTO `movies` (`title`, `genre`, `release_year`, `rating`, `description`) VALUES
  ('Inception',       'Sci-Fi',    2010, 8.8, 'A thief who steals corporate secrets through dream-sharing technology.'),
  ('Interstellar',    'Sci-Fi',    2014, 8.6, 'A team of explorers travel through a wormhole in space.'),
  ('The Dark Knight', 'Action',    2008, 9.0, 'Batman faces the Joker, a criminal mastermind.'),
  ('Parasite',        'Thriller',  2019, 8.5, 'A poor family schemes to become employed by a wealthy family.'),
  ('Spirited Away',   'Animation', 2001, 8.6, 'A young girl wanders into a world ruled by spirits and witches.');
