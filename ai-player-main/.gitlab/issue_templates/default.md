## Gedetailleerde omschrijving
**Als** een AI-Speler 
**Wil** ik een zet kunnen uitvoeren
**Zodat** ik MCTS kan toepassen om de best mogelijke zet te bepalen.

## Aanpassingen aan het domeinmodel
* Nieuwe klassen: game; MCTS; MCTSNode; TicTacToe
* Aangepaste klassen: 

---
## API-Contract
* Endpoint: POST /api/game/move/tictactoe
* Authenticatie vereist?
* Request Body (JSON):
    ```
        {
         "boardState": [
           ["1", "-1", "1"],
           ["-1", "1", "-1"],
           ["0", "0", "0"]
         ],
         "currentPlayer": "-1"
        }
    ```
* Success Response (JSON):
    ```
      {
        "best_move": 6,
        "row": 2,
        "col": 0
      }
    ```


---

## Taken
* API & Setup:
    * [ ] API endpoint aanmaken
    * [ ] Keycloak-beveiliging implementeren voor dit endpoint. 

* Kernlogica:
    * [ ] MCTS implementeren
    * [ ] Kernlogica koppelen aan het API endpoint

* Testing & DevOps:
    * [ ] Unit tests schrijven voor de kernlogica/algoritme 
    * [ ] Integratietest schrijven voor de API-call
    * [ ] API-documentatie bijwerken
    * [ ] CI/CD-pipeline valideren voor deze service

---

## Acceptatiecriteria

```
Background:
  Given de AI-service draait
  And de service is geauthenticeerd via Keycloak

Scenario: De AI-speler kiest een winnende zet
  Given de AI-service ontvangt de volgende Tic-Tac-Toe 'gameState' op 'POST /api/game/move':
    """
    {
      "boardState": [
         ["1", "-1", "1"],
         ["-1", "1", "-1"],
         ["0", "0", "0"]
      ],
      "currentPlayer": "-1"
    }
    """
  When de AI-service de zet berekent
  Then de service stuurt een '200 OK' response terug
  And de response body bevat de winnende zet:
    """
    {
      "best_move": 6,
      "row": 2,
      "col": 0
    }
    """


Scenario: De AI-speler blokkeert een tegenstander
  Given de AI-service ontvangt de volgende Tic-Tac-Toe 'gameState' op 'POST /api/game/move':
    """
    {
      "boardState": [
         ["1", "-1", "0"],
         ["-1", "1", "0"],
         ["0", "0", "0"]
      ],
      "currentPlayer": "-1"
    }
    """
...
  When de AI-service de zet berekend
  Then de service stuurt een '200 OK' response terug
  And de response body bevat volgende zet
    """
    {
      "best_move":8,
      "row": 2,
      "col": 2
    }
    """

    
```