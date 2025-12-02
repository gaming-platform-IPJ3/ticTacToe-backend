import math
from pydantic import BaseModel
from typing import Optional

class MCTSConfigDTO(BaseModel):
    iterations: Optional[int] = 1000
    exploration: Optional[float] = math.sqrt(2)