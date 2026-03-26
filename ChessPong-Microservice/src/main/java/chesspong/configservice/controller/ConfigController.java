package com.chesspong.configservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class ConfigController {
    
    @Autowired
    private ConfigService configService;
    
    @GetMapping("/game")
    public ResponseEntity<Map<String, String>> getGameConfig() {
        return ResponseEntity.ok(configService.getGameConfig());
    }
    
    @GetMapping("/piece-hp")
    public ResponseEntity<Map<String, Integer>> getPieceHP() {
        return ResponseEntity.ok(configService.getPieceHP());
    }
    
    @PutMapping("/piece-hp")
    public ResponseEntity<String> updatePieceHP(@RequestBody Map<String, Integer> hpConfig) {
        configService.updatePieceHP(hpConfig);
        return ResponseEntity.ok("Configuration mise à jour");
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        if (configService.isEJBConnected()) {
            return ResponseEntity.ok("OK - EJB connecté");
        }
        return ResponseEntity.status(503).body("EJB déconnecté");
    }
}