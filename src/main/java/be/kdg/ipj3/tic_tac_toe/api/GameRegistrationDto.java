package be.kdg.ipj3.tic_tac_toe.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameRegistrationDto {
    private String id;
    private String name;
    private String category;
    private String players;
    private String image;
    private String description;
    private String url;
}
//aanpassen naar record