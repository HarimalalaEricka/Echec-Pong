package chesspong.ejb.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "configuration")
@NamedQueries({
    @NamedQuery(name = "Configuration.findAll", 
                query = "SELECT c FROM Configuration c"),
    @NamedQuery(name = "Configuration.findByKey", 
                query = "SELECT c FROM Configuration c WHERE c.key = :key")
})
public class Configuration implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @Column(name = "config_key", length = 100)
    private String key;
    
    @Column(name = "config_value", length = 255, nullable = false)
    private String value;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    private Date updatedAt;
    
    // Constructeurs
    public Configuration() {
        this.updatedAt = new Date();
    }
    
    public Configuration(String key, String value, String description) {
        this.key = key;
        this.value = value;
        this.description = description;
        this.updatedAt = new Date();
    }
    
    // Getters et Setters
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    
    public String getValue() { return value; }
    public void setValue(String value) { 
        this.value = value; 
        this.updatedAt = new Date();
    }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = new Date();
    }
}