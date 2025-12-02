from typing import List
from domain.game_state.tic_tac_toe import TicTacToe
from domain.services.mcts.mcts import MCTS

class PlayerService:
    def __init__(self):
        pass

    def execute(self, board_state: List[List[str]], player_str: str, iterations: int, exploration: float) -> dict:

        current_player = self._parse_player(player_str)
        board_int = self._convert_board(board_state)

        state = TicTacToe(player=current_player, board=board_int)

        if state.is_terminal():
            return {"best_move": -1, "row": -1, "col": -1}

        mcts = MCTS(iterations=iterations, exploration=exploration)

        best_move, _ = mcts.search(state, root=None)

        if best_move == -1:
            return {"best_move": -1, "row": -1, "col": -1}

        row, col = self._index_to_row_col(best_move)

        return {"best_move": best_move, "row": row, "col": col}


    # --- Helper functies ---
    def _parse_player(self, p_str: str) -> int:
        try:
            p = int(p_str)
            if p not in [1, -1]:
                raise ValueError
            return p
        except (TypeError, ValueError):
            raise ValueError("Invalid currentPlayer: expected '1' or '-1'.")

    def _convert_board(self, board_state) -> List[List[int]]:
        if len(board_state) != 3:
            raise ValueError("Board must be 3x3")
        converted = []
        for row in board_state:
            if len(row) != 3:
                raise ValueError("Board must be 3x3")
            try:
                converted.append([int(cell) for cell in row])
            except ValueError:
                raise ValueError("Board must contain valid integers")
        return converted

    def _index_to_row_col(self, index):
        return index // 3, index % 3