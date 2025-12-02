from fastapi.testclient import TestClient
from unittest.mock import MagicMock

from main import app

client = TestClient(app)

# --- Scenario 1: Winning move ---
def test_ai_selects_winning_move():
    request_body = {
        "boardState": [
            ["1", "1", "-1"],
            ["-1", "-1", "1"],
            ["0", "0", "0"]
        ],
        "currentPlayer": "-1"
    }
    response = client.post("/api/tictactoe/ai-move", json=request_body)
    assert response.status_code == 200
    assert response.json() == {"best_move": 6, "row": 2, "col": 0}

# --- Scenario 2: Blocking move ---
def test_ai_blocks_opponent():
    request_body = {
        "boardState": [
            ["1", "-1", "0"],
            ["-1", "1", "0"],
            ["0", "0", "0"]
        ],
        "currentPlayer": "-1"
    }
    response = client.post("/api/tictactoe/ai-move", json=request_body)
    assert response.status_code == 200
    assert response.json() == {"best_move": 8, "row": 2, "col": 2}

# --- Scenario 4: Invalid board size ---
def test_invalid_board_state():
    request_body = {
        "boardState": [["1", "-1"], ["0", "1", "-1"]],
        "currentPlayer": "-1"
    }
    response = client.post("/api/tictactoe/ai-move", json=request_body)
    assert response.status_code == 400
    assert "Board must be 3x3" in response.json()['detail']

# --- Scenario 5: Invalid currentPlayer ---
def test_invalid_current_player():
    request_body = {
        "boardState": [["0", "0", "0"], ["0", "0", "0"], ["0", "0", "0"]],
        "currentPlayer": "5"
    }
    response = client.post("/api/tictactoe/ai-move", json=request_body)
    assert response.status_code == 400
    assert "Invalid currentPlayer" in response.json()['detail']

# --- Scenario 5: AI kan geen zet vinden (om welke reden dan ook) → zet -1 en rij/kolom -1 terug ---
def test_ai_move_no_move_found_returns_negative(monkeypatch):
    from domain.services.mcts.mcts import MCTS

    def fake_search(self, state, root=None):
        return -1, None

    monkeypatch.setattr(MCTS, "search", fake_search)

    payload = {
        "boardState": [["0","0","0"],["0","0","0"],["0","0","0"]],
        "currentPlayer": "1"
    }
    response = client.post("/api/tictactoe/ai-move", json=payload)
    data = response.json()
    assert response.status_code == 200
    assert data["best_move"] == -1