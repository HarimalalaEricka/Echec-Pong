CREATE DATABASE chesspong_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chesspong_db;
-- Table configuration
-- Table CONFIGURATION
CREATE TABLE CONFIGURATION (
    CONFIG_ID VARCHAR(100) PRIMARY KEY,
    CONFIG_VALUE VARCHAR(255) NOT NULL,
    CONFIG_DESCRIPTION VARCHAR(500),
    UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table PIECE_HP
CREATE TABLE PIECE_HP (
    PIECE_ID VARCHAR(50) PRIMARY KEY,
    HP INT NOT NULL,
    DAMAGE_FACTOR DECIMAL(3,2) DEFAULT 1.00,
    COLOR VARCHAR(20),
    CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Données initiales pour CONFIGURATION
INSERT INTO CONFIGURATION (CONFIG_ID, CONFIG_VALUE, CONFIG_DESCRIPTION) VALUES
('BOARD_WIDTH', '8', 'Nombre de colonnes du plateau'),
('BOARD_HEIGHT', '8', 'Nombre de lignes du plateau'),
('CELL_SIZE', '50', 'Taille d''une case en pixels'),
('BALL_SPEED', '5', 'Vitesse initiale de la balle'),
('PADDLE_WIDTH', '100', 'Largeur de la barrière'),
('PADDLE_SPEED', '20', 'Vitesse de déplacement de la barrière'),
('WINNING_SCORE', '10', 'Score pour gagner'),
('SERVER_PORT', '5000', 'Port du serveur de jeu'),
('MAX_PLAYERS', '2', 'Nombre maximum de joueurs'),
('GAME_SPEED', '60', 'FPS du jeu');

-- Données initiales pour PIECE_HP
INSERT INTO piece_health_points (PIECE_ID, HP, DAMAGE_FACTOR, COLOR) VALUES
('PAWN_B', 1, 1.0, 'BLACK'),
('ROOK_B', 5, 1.5, 'BLACK'),
('KNIGHT_B', 3, 1.2, 'BLACK'),
('BISHOP_B', 3, 1.2, 'BLACK'),
('QUEEN_B', 9, 2.0, 'BLACK'),
('KING_B', 1, 0.5, 'BLACK'),
('PAWN', 1, 1.0, 'WHITE'),
('ROOK', 5, 1.5, 'WHITE'),
('KNIGHT', 3, 1.2, 'WHITE'),
('BISHOP', 3, 1.2, 'WHITE'),
('QUEEN', 9, 2.0, 'WHITE'),
('KING', 1, 0.5, 'WHITE');


-- Supprimer les colonnes qui ne correspondent pas à l'entité
ALTER TABLE configuration 
DROP COLUMN CONFIG_ID,
DROP COLUMN CONFIG_DESCRIPTION,
DROP COLUMN CONFIG_VALUE;

-- La table devrait maintenant avoir cette structure :
-- config_key     (varchar)    -> correspond à @Id @Column(name = "config_key")
-- config_value   (varchar)    -> correspond à @Column(name = "config_value")
-- description    (varchar)    -> correspond à @Column(name = "description")
-- UPDATED_AT     (timestamp)  -> correspond à @Column(name = "updated_at")

-- Vérifier la structure
DESC configuration;