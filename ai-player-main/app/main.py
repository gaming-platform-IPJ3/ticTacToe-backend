import uvicorn
from fastapi import FastAPI

from api.dto.mcts_request import MCTSConfigDTO
from api.router import router

# Globale config met default waarden
current_config = MCTSConfigDTO()
# --- FastAPI setup ---
app = FastAPI()
app.include_router(router)

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
