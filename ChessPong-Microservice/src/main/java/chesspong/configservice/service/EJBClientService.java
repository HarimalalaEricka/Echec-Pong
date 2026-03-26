package com.chesspong.configservice.service;

import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import javax.naming.Context;
import javax.naming.InitialContext;
import java.util.Properties;

@Service
public class EJBClientService {
    
    private ConfigServiceRemote ejbProxy;
    
    @PostConstruct
    public void init() {
        try {
            Properties props = new Properties();
            props.put(Context.INITIAL_CONTEXT_FACTORY, 
                "org.wildfly.naming.client.WildFlyInitialContextFactory");
            props.put(Context.PROVIDER_URL, 
                "http-remoting://localhost:8080");
            
            Context ctx = new InitialContext(props);
            
            ejbProxy = (ConfigServiceRemote) ctx.lookup(
                "ejb:/chesspong-ejb-1.0-SNAPSHOT/ConfigServiceBean!chesspong.ejb.service.ConfigServiceRemote"
            );
            
            System.out.println("✅ Microservice connecté à l'EJB");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur connexion EJB: " + e.getMessage());
            throw new RuntimeException("Impossible de se connecter à l'EJB", e);
        }
    }
    
    public Map<String, String> getGameConfig() {
        return ejbProxy.getGameConfig();
    }
    
    public Map<String, Integer> getPieceHP() {
        return ejbProxy.getPieceHP();
    }
    
    public void updatePieceHP(Map<String, Integer> hpConfig) {
        ejbProxy.saveAllPieceHP(hpConfig);
    }
    
    public boolean testConnection() {
        return ejbProxy.testConnection();
    }
}