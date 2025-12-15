package be.kdg.ipj3.tic_tac_toe.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameRegistrationDto {
    private String id;
    private String name;
    private String category;
    private String players;
    private String imageUrl;
    private String description;
    private String backendUrl;
    private String frontendUrl;
    private BigDecimal price;
    private boolean hasAiMode;
}
//aanpassen naar record