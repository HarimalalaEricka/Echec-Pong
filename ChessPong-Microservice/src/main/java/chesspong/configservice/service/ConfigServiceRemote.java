package com.chesspong.configservice.service;

import java.util.Map;

// Cette interface doit MATCHER exactement celle de ton EJB
// Copie-la depuis ton projet EJB ou crée une version minimale
public interface ConfigServiceRemote {
    Map<String, String> getGameConfig();
    Map<String, Integer> getPieceHP();
    Map<String, Integer> getPieceHPByColor(String color);
    void updateGameConfig(String key, String value);
    void updatePieceHP(String pieceType, Integer healthPoints, String color);
    void saveAllPieceHP(Map<String, Integer> hpConfig);
    void saveAllConfig(Map<String, String> config);
    boolean testConnection();
}