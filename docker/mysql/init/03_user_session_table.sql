USE `kinthrahub`;

CREATE TABLE IF NOT EXISTS `user_session_table` (
    `session_id` VARCHAR(36) NOT NULL,
    `created_by` VARCHAR(255) NOT NULL,
    `created_on` DATETIME(6) NOT NULL,
    `is_active` BIT(1) NOT NULL,
    `modified_by` VARCHAR(255) DEFAULT NULL,
    `modified_on` DATETIME(6) DEFAULT NULL,
    `expires_on` DATETIME(6) NOT NULL,
    `user_id` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`session_id`),
    UNIQUE KEY `user_id` (`user_id`)
)