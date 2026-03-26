package chesspong.configservice.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class GameConfigDTO {
    @NotNull(message = "La configuration ne peut pas être nulle")
    private Map<String, String> config;
    
    @Min(value = 1, message = "La version doit être supérieure à 0")
    private int version = 1;
    
    private String updatedBy;
    
    public GameConfigDTO() {}
    
    public GameConfigDTO(Map<String, String> config) {
        this.config = config;
    }
}