package chesspong.ejb.service;

import jakarta.ejb.Remote;
import java.util.Map;

@Remote
public interface ConfigServiceRemote {
    
    Map<String, String> getGameConfig();
    Map<String, Integer> getPieceHP();
    Map<String, Integer> getPieceHPByColor(String color);
    void updateGameConfig(String key, String value);
    void updatePieceHP(String pieceType, Integer healthPoints, String color);
    void saveAllConfig(Map<String, String> config);
    void saveAllPieceHP(Map<String, Integer> hpConfig);  // Assurez-vous qu'elle existe
    boolean testConnection();
    
}