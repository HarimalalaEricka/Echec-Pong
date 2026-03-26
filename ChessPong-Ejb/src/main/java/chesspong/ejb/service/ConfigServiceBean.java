package chesspong.ejb.service;

import chesspong.ejb.entity.Configuration;
import chesspong.ejb.entity.PieceHP;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Stateless
public class ConfigServiceBean implements ConfigServiceRemote {
    
    @PersistenceContext(unitName = "chesspongPU")
    private EntityManager em;
    
    @Override
    public Map<String, String> getGameConfig() {
        Map<String, String> configMap = new HashMap<>();
        
        try {
            TypedQuery<Configuration> query = em.createNamedQuery("Configuration.findAll", Configuration.class);
            List<Configuration> configs = query.getResultList();
            
            for (Configuration config : configs) {
                configMap.put(config.getKey(), config.getValue());
            }
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur récupération configuration: " + e.getMessage());
            // Retourner les valeurs par défaut
            configMap = getDefaultConfig();
        }
        
        return configMap;
    }
    
    @Override
    public Map<String, Integer> getPieceHP() {
        Map<String, Integer> hpMap = new HashMap<>();
        
        try {
            TypedQuery<PieceHP> query = em.createNamedQuery("PieceHP.findAll", PieceHP.class);
            List<PieceHP> pieces = query.getResultList();
            
            System.out.println("[EJB] Nombre de pièces trouvées dans piece_hp: " + pieces.size());
            
            for (PieceHP piece : pieces) {
                // Utiliser PIECE_ID directement (PAWN, PAWN_B, etc.)
                hpMap.put(piece.getPieceId(), piece.getHealthPoints());
                System.out.println("[EJB] Chargé: " + piece.getPieceId() + " = " + piece.getHealthPoints());
            }
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur récupération HP: " + e.getMessage());
            e.printStackTrace();
            hpMap = getDefaultPieceHP();
        }
        
        return hpMap;
    }
    
    @Override
    public Map<String, Integer> getPieceHPByColor(String color) {
        Map<String, Integer> hpMap = new HashMap<>();
        
        try {
            TypedQuery<PieceHP> query = em.createNamedQuery("PieceHP.findByColor", PieceHP.class);
            query.setParameter("pieceColor", color);
            List<PieceHP> pieces = query.getResultList();
            
            for (PieceHP piece : pieces) {
                hpMap.put(piece.getPieceId(), piece.getHealthPoints());
            }
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur récupération HP par couleur: " + e.getMessage());
        }
        
        return hpMap;
    }
    
    @Override
    public void updateGameConfig(String key, String value) {
        try {
            Configuration config = em.find(Configuration.class, key);
            
            if (config == null) {
                config = new Configuration(key, value, "Mis à jour via EJB");
                em.persist(config);
            } else {
                config.setValue(value);
                em.merge(config);
            }
            
            System.out.println("[EJB] Configuration mise à jour: " + key + " = " + value);
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur mise à jour config: " + e.getMessage());
            throw new RuntimeException("Erreur mise à jour configuration", e);
        }
    }
    
    @Override
    public void updatePieceHP(String pieceType, Integer healthPoints, String color) {
        try {
            // Convertir en PIECE_ID
            String pieceId = convertToPieceId(pieceType, color);
            
            System.out.println("[EJB] Mise à jour HP: pieceId=" + pieceId + 
                             ", type=" + pieceType + ", color=" + color + ", hp=" + healthPoints);
            
            // Chercher par PIECE_ID
            PieceHP piece = em.find(PieceHP.class, pieceId);
            
            if (piece == null) {
                piece = new PieceHP(pieceId, healthPoints, color);
                em.persist(piece);
                System.out.println("[EJB] Nouvelle pièce créée: " + pieceId);
            } else {
                piece.setHealthPoints(healthPoints);
                piece.setColor(color);
                em.merge(piece);
                System.out.println("[EJB] Pièce mise à jour: " + pieceId);
            }
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur mise à jour HP: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur mise à jour points de vie", e);
        }
    }

    
    
    @Override
    public void saveAllPieceHP(Map<String, Integer> hpConfig) {
        try {
            System.out.println("[EJB] Sauvegarde complète des HP dans piece_hp: " + hpConfig.size() + " entrées");
            
            // Supprimer toutes les entrées existantes
            TypedQuery<PieceHP> deleteQuery = em.createQuery("DELETE FROM PieceHP", PieceHP.class);
            int deleted = deleteQuery.executeUpdate();
            System.out.println("[EJB] " + deleted + " entrées supprimées de piece_hp");
            
            // Ajouter toutes les nouvelles entrées
            for (Map.Entry<String, Integer> entry : hpConfig.entrySet()) {
                String key = entry.getKey();  // Format: Pion_WHITE, Tour_BLACK, etc.
                Integer hp = entry.getValue();
                
                System.out.println("[EJB] Traitement: " + key + " = " + hp);
                
                // Extraire type et couleur
                String[] parts = key.split("_");
                if (parts.length >= 2) {
                    String pieceType = parts[0];
                    String pieceColor = parts[1];
                    
                    // Convertir en PIECE_ID
                    String pieceId = convertToPieceId(pieceType, pieceColor);
                    
                    // Créer l'entité
                    PieceHP piece = new PieceHP(pieceId, hp, pieceColor);
                    em.persist(piece);
                    
                    System.out.println("[EJB] Sauvegardé dans piece_hp: " + pieceId + " = " + hp);
                } else {
                    System.err.println("[EJB] Format de clé invalide: " + key);
                }
            }
            
            System.out.println("[EJB] Sauvegarde HP terminée dans piece_hp");
            
        } catch (Exception e) {
            System.err.println("[EJB] Erreur sauvegarde complète HP: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur sauvegarde HP", e);
        }
    }

    
    @Override
    public void saveAllConfig(Map<String, String> config) {
        for (Map.Entry<String, String> entry : config.entrySet()) {
            updateGameConfig(entry.getKey(), entry.getValue());
        }
    }
    
    @Override
    public boolean testConnection() {
        try {
            // Tester la connexion en exécutant une requête simple
            em.createQuery("SELECT COUNT(c) FROM Configuration c").getSingleResult();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Méthode utilitaire pour convertir Pion_WHITE -> PAWN, Pion_BLACK -> PAWN_B
    private String convertToPieceId(String pieceType, String color) {
        // Convertir le type français en anglais
        String englishType = convertFrenchToEnglish(pieceType);
        
        if ("BLACK".equalsIgnoreCase(color)) {
            return englishType + "_B";
        }
        return englishType;
    }
    
    private String convertFrenchToEnglish(String frenchType) {
        switch(frenchType.toUpperCase()) {
            case "PION": return "PAWN";
            case "TOUR": return "ROOK";
            case "CAVALIER": return "KNIGHT";
            case "FOU": return "BISHOP";
            case "REINE": return "QUEEN";
            case "ROI": return "KING";
            default: return frenchType.toUpperCase();
        }
    }
    
    private Map<String, String> getDefaultConfig() {
        Map<String, String> defaultConfig = new HashMap<>();
        defaultConfig.put("BOARD_WIDTH", "8");
        defaultConfig.put("BOARD_HEIGHT", "8");
        defaultConfig.put("CELL_SIZE", "50");
        defaultConfig.put("BALL_SPEED", "5");
        defaultConfig.put("PADDLE_WIDTH", "100");
        defaultConfig.put("PADDLE_SPEED", "20");
        defaultConfig.put("WINNING_SCORE", "10");
        defaultConfig.put("SERVER_PORT", "5000");
        return defaultConfig;
    }
    
    private Map<String, Integer> getDefaultPieceHP() {
        Map<String, Integer> defaultHP = new HashMap<>();
        // Format PIECE_ID pour piece_hp
        defaultHP.put("PAWN", 1);        // Pion blanc
        defaultHP.put("PAWN_B", 1);      // Pion noir
        defaultHP.put("ROOK", 5);        // Tour blanc
        defaultHP.put("ROOK_B", 5);      // Tour noir
        defaultHP.put("KNIGHT", 3);      // Cavalier blanc
        defaultHP.put("KNIGHT_B", 3);    // Cavalier noir
        defaultHP.put("BISHOP", 3);      // Fou blanc
        defaultHP.put("BISHOP_B", 3);    // Fou noir
        defaultHP.put("QUEEN", 9);       // Reine blanc
        defaultHP.put("QUEEN_B", 9);     // Reine noir
        defaultHP.put("KING", 1);        // Roi blanc
        defaultHP.put("KING_B", 1);      // Roi noir
        return defaultHP;
    }


}