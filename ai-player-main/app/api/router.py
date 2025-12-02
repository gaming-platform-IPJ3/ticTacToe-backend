from fastapi import APIRouter, HTTPException
from api.dto.move_request import MoveRequest
from api.dto.move_response import MoveResponse
from application.service import PlayerService

router = APIRouter()

@router.post("/api/tictactoe/ai-move", response_model=MoveResponse)
def get_best_move(request: MoveRequest):
    service = PlayerService()

    try:
        result = service.execute(
            board_state=request.boardState,
            player_str=request.currentPlayer,
            iterations=request.iterations,
            exploration=request.exploration
        )
        return MoveResponse(**result)

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        raise HTTPException(status_code=500, detail="Internal Server Error")

