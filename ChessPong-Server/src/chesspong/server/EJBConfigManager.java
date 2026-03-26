package chesspong.server;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;

public class EJBConfigManager {
    
    private RestTemplate restTemplate;
    private String microserviceUrl = "http://localhost:8081";  // URL du microservice
    private Map<String, String> gameConfig;
    private Map<String, Integer> pieceHP;
    
    public EJBConfigManager() {
        this.restTemplate = new RestTemplate();
        chargerConfigDepuisMicroservice();
    }
    
    private void chargerConfigDepuisMicroservice() {
        try {
            System.out.println("Connexion au microservice de configuration...");
            System.out.println("URL: " + microserviceUrl);
            
            // 1. Récupérer la configuration du jeu
            String gameConfigUrl = microserviceUrl + "/api/config/game";
            ResponseEntity<Map> gameResponse = restTemplate.getForEntity(
                gameConfigUrl, Map.class);
            
            if (gameResponse.getStatusCode() == HttpStatus.OK) {
                gameConfig = gameResponse.getBody();
                System.out.println("✅ Configuration jeu chargée: " + gameConfig.size() + " paramètres");
            } else {
                throw new RuntimeException("Erreur HTTP: " + gameResponse.getStatusCode());
            }
            
            // 2. Récupérer les points de vie
            String hpUrl = microserviceUrl + "/api/config/piece-hp";
            ResponseEntity<Map> hpResponse = restTemplate.getForEntity(
                hpUrl, Map.class);
            
            if (hpResponse.getStatusCode() == HttpStatus.OK) {
                pieceHP = hpResponse.getBody();
                System.out.println("✅ Points de vie chargés: " + pieceHP.size() + " pièces");
            } else {
                throw new RuntimeException("Erreur HTTP: " + hpResponse.getStatusCode());
            }
            
            // Vérifier la santé du microservice
            String healthUrl = microserviceUrl + "/health/readiness";
            ResponseEntity<String> healthResponse = restTemplate.getForEntity(
                healthUrl, String.class);
            
            if (healthResponse.getStatusCode() == HttpStatus.OK) {
                System.out.println("✅ Microservice en bonne santé: " + healthResponse.getBody());
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur avec le microservice: " + e.getMessage());
            e.printStackTrace();
            System.out.println("Utilisation des valeurs par défaut...");
            chargerValeursParDefaut();
        }
    }
    
    public boolean savePieceHPConfiguration(Map<String, Integer> hpConfig) {
        try {
            System.out.println("\n[MICROSERVICE] Sauvegarde configuration HP...");
            System.out.println("Configuration à sauvegarder (" + hpConfig.size() + " entrées):");
            
            for (Map.Entry<String, Integer> entry : hpConfig.entrySet()) {
                System.out.println("  " + entry.getKey() + " = " + entry.getValue());
            }
            
            String url = microserviceUrl + "/api/config/piece-hp";
            
            // Préparer les headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            
            // Créer la requête
            HttpEntity<Map<String, Integer>> request = new HttpEntity<>(hpConfig, headers);
            
            // Envoyer la requête PUT
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.PUT, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("✅ Configuration HP sauvegardée via microservice");
                
                // Mettre à jour le cache local
                this.pieceHP = new HashMap<>(hpConfig);
                
                return true;
            } else {
                System.err.println("❌ Erreur HTTP: " + response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde de la configuration HP:");
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean saveGameConfiguration(Map<String, String> gameConfig) {
        try {
            System.out.println("\n[MICROSERVICE] Sauvegarde configuration jeu...");
            System.out.println("Configuration à sauvegarder (" + gameConfig.size() + " paramètres):");
            
            for (Map.Entry<String, String> entry : gameConfig.entrySet()) {
                System.out.println("  " + entry.getKey() + " = " + entry.getValue());
            }
            
            // Note: Tu dois d'abord ajouter l'endpoint dans ton microservice
            // Pour l'instant, on va appeler l'EJB directement ou mettre en cache
            System.out.println("⚠️  Fonctionnalité à implémenter dans le microservice");
            
            // Solution temporaire: mettre en cache local
            this.gameConfig = new HashMap<>(gameConfig);
            System.out.println("✅ Configuration jeu mise en cache local");
            
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde de la configuration jeu:");
            e.printStackTrace();
            return false;
        }
    }
    
    public Map<String, Integer> getPieceHP() {
        try {
            System.out.println("[MICROSERVICE] Chargement configuration HP...");
            
            String url = microserviceUrl + "/api/config/piece-hp";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                pieceHP = response.getBody();
                System.out.println("✅ Configuration HP chargée: " + pieceHP.size() + " entrées");
                return pieceHP;
            } else {
                throw new RuntimeException("Erreur HTTP: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur chargement HP: " + e.getMessage());
            return getDefaultHPConfig();
        }
    }
    
    public boolean isMicroserviceAvailable() {
        try {
            String url = microserviceUrl + "/health/liveness";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getMicroserviceHealth() {
        try {
            String url = microserviceUrl + "/health/readiness";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getBody();
        } catch (Exception e) {
            return "Microservice indisponible: " + e.getMessage();
        }
    }
    
    private void chargerValeursParDefaut() {
        gameConfig = new HashMap<>();
        gameConfig.put("BOARD_WIDTH", "8");
        gameConfig.put("BOARD_HEIGHT", "8");
        gameConfig.put("CELL_SIZE", "50");
        gameConfig.put("BALL_SPEED", "3");
        gameConfig.put("PADDLE_WIDTH", "50");
        gameConfig.put("PADDLE_SPEED", "20");
        gameConfig.put("WINNING_SCORE", "10");
        
        pieceHP = getDefaultHPConfig();
    }
    
    private Map<String, Integer> getDefaultHPConfig() {
        Map<String, Integer> defaultHP = new HashMap<>();
        defaultHP.put("Pion_BLACK", 1);
        defaultHP.put("Tour_BLACK", 5);
        defaultHP.put("Cavalier_BLACK", 3);
        defaultHP.put("Fou_BLACK", 3);
        defaultHP.put("Reine_BLACK", 9);
        defaultHP.put("Roi_BLACK", 1);
        defaultHP.put("Pion_WHITE", 1);
        defaultHP.put("Tour_WHITE", 5);
        defaultHP.put("Cavalier_WHITE", 3);
        defaultHP.put("Fou_WHITE", 3);
        defaultHP.put("Reine_WHITE", 9);
        defaultHP.put("Roi_WHITE", 1);
        return defaultHP;
    }
    
    public int getBoardWidth() {
        return Integer.parseInt(gameConfig.getOrDefault("BOARD_WIDTH", "8"));
    }
    
    public int getBoardHeight() {
        return Integer.parseInt(gameConfig.getOrDefault("BOARD_HEIGHT", "8"));
    }
    
    public int getCellSize() {
        return Integer.parseInt(gameConfig.getOrDefault("CELL_SIZE", "50"));
    }
    
    public int getPaddleWidth() {
        return Integer.parseInt(gameConfig.getOrDefault("PADDLE_WIDTH", "50"));
    }
    
    public void afficherConfig() {
        System.out.println("\n=== CONFIGURATION CHARGÉE (via Microservice) ===");
        System.out.println("Microservice: " + microserviceUrl);
        System.out.println("Statut: " + (isMicroserviceAvailable() ? "✅ Connecté" : "❌ Déconnecté"));
        System.out.println("Plateau: " + getBoardWidth() + "x" + getBoardHeight());
        System.out.println("Taille case: " + getCellSize());
        System.out.println("Points de vie:");
        
        if (pieceHP != null) {
            for (Map.Entry<String, Integer> entry : pieceHP.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " HP");
            }
        } else {
            System.out.println("  (non chargés)");
        }
        System.out.println("=================================================\n");
    }
}