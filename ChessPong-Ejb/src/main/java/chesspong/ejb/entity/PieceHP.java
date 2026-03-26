package chesspong.ejb.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "piece_hp")  // CHANGÉ : Utiliser piece_hp au lieu de piece_health_points
@NamedQueries({
    @NamedQuery(name = "PieceHP.findAll", 
                query = "SELECT p FROM PieceHP p"),
    // @NamedQuery(name = "PieceHP.findByType", 
    //             query = "SELECT p FROM PieceHP p WHERE p.pieceType = :pieceType"),
    @NamedQuery(name = "PieceHP.findByColor", 
                query = "SELECT p FROM PieceHP p WHERE p.color = :pieceColor")
})
public class PieceHP implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @Column(name = "PIECE_ID", length = 50)  // CHANGÉ : PIECE_ID au lieu de piece_type
    private String pieceId;  // CHANGÉ : PAWN, PAWN_B, ROOK, ROOK_B, etc.
    
    @Column(name = "HP", nullable = false)  // CHANGÉ : HP au lieu de health_points
    private Integer healthPoints;
    
    @Column(name = "DAMAGE_FACTOR")  // CHANGÉ : DAMAGE_FACTOR
    private Double damageFactor;
    
    @Column(name = "COLOR", length = 20)  // CHANGÉ : COLOR au lieu de piece_color
    private String color;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")  // CHANGÉ : CREATED_AT
    private Date createdAt;
    
    // Constructeurs
    public PieceHP() {
        this.createdAt = new Date();
        this.damageFactor = 1.0;
    }
    
    // Nouveau constructeur pour PIECE_ID
    public PieceHP(String pieceId, Integer healthPoints, String color) {
        this.pieceId = pieceId;
        this.healthPoints = healthPoints;
        this.color = color;
        this.damageFactor = calculateDamageFactor(healthPoints);
        this.createdAt = new Date();
    }
    
    // Ancien constructeur gardé pour compatibilité
    // public PieceHP(String pieceType, Integer healthPoints, String pieceColor) {
    //     // Convertir en format PIECE_ID
    //     String pieceId = convertToPieceId(pieceType, pieceColor);
    //     this.pieceId = pieceId;
    //     this.healthPoints = healthPoints;
    //     this.color = pieceColor;
    //     this.damageFactor = calculateDamageFactor(healthPoints);
    //     this.createdAt = new Date();
    // }
    
    // Getters et Setters
    public String getPieceId() { 
        return pieceId; 
    }
    
    public void setPieceId(String pieceId) { 
        this.pieceId = pieceId; 
    }
    
    // Méthode utilitaire pour obtenir le type de pièce (sans _B)
    public String getPieceType() {
        if (pieceId == null) return null;
        if (pieceId.endsWith("_B")) {
            return pieceId.substring(0, pieceId.length() - 2);
        }
        return pieceId;
    }
    
    // Méthode utilitaire pour obtenir la couleur déduite
    public String getPieceColor() {
        if (color != null) {
            return color;
        }
        // Déduire de PIECE_ID si color est null
        if (pieceId != null && pieceId.endsWith("_B")) {
            return "BLACK";
        }
        return "WHITE";
    }
    
    public Integer getHealthPoints() { 
        return healthPoints; 
    }
    
    public void setHealthPoints(Integer healthPoints) { 
        this.healthPoints = healthPoints;
        // Recalculer le damage factor si HP change
        this.damageFactor = calculateDamageFactor(healthPoints);
    }
    
    public Double getDamageFactor() { 
        return damageFactor; 
    }
    
    public void setDamageFactor(Double damageFactor) { 
        this.damageFactor = damageFactor; 
    }
    
    public String getColor() { 
        return color; 
    }
    
    public void setColor(String color) { 
        this.color = color; 
    }
    
    public Date getCreatedAt() { 
        return createdAt; 
    }
    
    public void setCreatedAt(Date createdAt) { 
        this.createdAt = createdAt; 
    }
    
    // Méthodes utilitaires
    private Double calculateDamageFactor(int hp) {
        // Logique de calcul basée sur les HP
        if (hp >= 9) return 2.0;
        if (hp >= 5) return 1.5;
        if (hp >= 3) return 1.2;
        return 1.0;
    }
    
    private String convertToPieceId(String pieceType, String pieceColor) {
        // Convertir Pion_WHITE -> PAWN, Pion_BLACK -> PAWN_B, etc.
        String baseId = convertFrenchToEnglish(pieceType);
        if ("BLACK".equalsIgnoreCase(pieceColor)) {
            return baseId + "_B";
        }
        return baseId;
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
    
    @Override
    public String toString() {
        return "PieceHP{" +
               "pieceId='" + pieceId + '\'' +
               ", healthPoints=" + healthPoints +
               ", color='" + color + '\'' +
               ", damageFactor=" + damageFactor +
               ", createdAt=" + createdAt +
               '}';
    }
}