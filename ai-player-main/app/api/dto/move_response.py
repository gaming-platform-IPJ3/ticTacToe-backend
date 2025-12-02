from pydantic import BaseModel

class MoveResponse(BaseModel):
    best_move: int
    row: int
    col: int
