package com.chesspong.configservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.chesspong.configservice.service.ConfigService;

@RestController
@RequestMapping("/health")
public class HealthController {
    
    @Autowired
    private ConfigService configService;
    
    @GetMapping("/liveness")
    public ResponseEntity<String> liveness() {
        return ResponseEntity.ok("ALIVE");
    }
    
    @GetMapping("/readiness")
    public ResponseEntity<String> readiness() {
        if (configService.isEJBConnected()) {
            return ResponseEntity.ok("READY - EJB connecté");
        } else {
            return ResponseEntity.status(503)
                .body("NOT READY - EJB déconnecté");
        }
    }
    
    @GetMapping("/ejb-status")
    public ResponseEntity<Boolean> ejbStatus() {
        return ResponseEntity.ok(configService.isEJBConnected());
    }
}