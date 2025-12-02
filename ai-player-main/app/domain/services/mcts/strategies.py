import random
from abc import ABC, abstractmethod
from copy import deepcopy
from .node import MCTSNode


# --- Interfaces ---

class ExpansionStrategy(ABC):
    @abstractmethod
    def expand(self, node: MCTSNode):
        pass


class RolloutStrategy(ABC):
    @abstractmethod
    def select_move(self, state):
        pass


class SimulationStrategy(ABC):
    @abstractmethod
    def simulate(self, state, player):
        pass


# --- Default Implementations ---

class DefaultExpansionStrategy(ExpansionStrategy):
    def expand(self, node: MCTSNode):
        if not node.untried_moves:
            return None
        move = random.choice(node.untried_moves)
        node.untried_moves.remove(move)

        new_state = node.state.make_move(move)
        child_node = MCTSNode(new_state, parent=node, move=move)
        node.children.append(child_node)
        return child_node


class DefaultRolloutStrategy(RolloutStrategy):
    def select_move(self, state):
        # Probeer te winnen
        current_player = state.current_player()
        legal_moves = state.legal_move()

        for move in legal_moves:
            if state.make_move(move).result() == current_player:
                return move

        # Blokkeer de ander
        opponent = -current_player
        for move in legal_moves:
            if state.make_move(move).result() == opponent:
                return move

        return random.choice(legal_moves)


class DefaultSimulationStrategy(SimulationStrategy):
    def __init__(self, rollout_policy: RolloutStrategy = None):
        self.rollout_policy = rollout_policy or DefaultRolloutStrategy()

    def simulate(self, state, player):
        sim_state = deepcopy(state)
        while not sim_state.is_terminal():
            move = self.rollout_policy.select_move(sim_state)
            sim_state = sim_state.make_move(move)

        sim_result = sim_state.result()

        # Mapping resultaat naar score
        if sim_result == player:
            return 1
        elif sim_result == 0:
            return 0
        else:
            return -1