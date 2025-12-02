from pydantic import BaseModel, Field
from typing import List, Optional


class MoveRequest(BaseModel):
    boardState: List[List[str]]
    currentPlayer: str
    iterations: Optional[int] = Field(default=1000, gt=0)
    exploration: Optional[float] = Field(default=1.414, ge=0)

