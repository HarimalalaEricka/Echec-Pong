package com.chesspong.configservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;

@Service
public class ConfigService {
    
    @Autowired
    private EJBClientService ejbClientService;
    
    private Map<String, String> configCache = new HashMap<>();
    private Map<String, Integer> hpCache = new HashMap<>();
    
    public Map<String, String> getGameConfig() {
        if (configCache.isEmpty()) {
            configCache = ejbClientService.getGameConfig();
        }
        return new HashMap<>(configCache); // Retourne une copie
    }
    
    public Map<String, Integer> getPieceHP() {
        if (hpCache.isEmpty()) {
            hpCache = ejbClientService.getPieceHP();
        }
        return new HashMap<>(hpCache);
    }
    
    public void updatePieceHP(Map<String, Integer> newHpConfig) {
        // Valider les données
        validateHPConfig(newHpConfig);
        
        // Mettre à jour via EJB
        ejbClientService.updatePieceHP(newHpConfig);
        
        // Mettre à jour le cache
        hpCache.clear();
        hpCache.putAll(newHpConfig);
    }
    
    public void updateGameConfig(String key, String value) {
        // Pour plus tard si tu veux mettre à jour config par clé
        Map<String, String> currentConfig = getGameConfig();
        currentConfig.put(key, value);
        
        // Ici tu devrais aussi appeler EJB si tu as une méthode update
        configCache = currentConfig;
    }
    
    public boolean isEJBConnected() {
        try {
            return ejbClientService.testConnection();
        } catch (Exception e) {
            return false;
        }
    }
    
    private void validateHPConfig(Map<String, Integer> hpConfig) {
        if (hpConfig == null || hpConfig.isEmpty()) {
            throw new IllegalArgumentException("Configuration HP vide");
        }
        
        for (Map.Entry<String, Integer> entry : hpConfig.entrySet()) {
            if (entry.getValue() == null || entry.getValue() < 1) {
                throw new IllegalArgumentException(
                    "HP invalide pour " + entry.getKey() + ": " + entry.getValue()
                );
            }
        }
    }
}