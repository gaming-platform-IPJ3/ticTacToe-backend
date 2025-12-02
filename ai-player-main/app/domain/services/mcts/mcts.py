import math
from copy import deepcopy
from typing import Optional

# Relatieve imports binnen je module
from .node import MCTSNode
from .strategies import (
    ExpansionStrategy, SimulationStrategy,
    DefaultExpansionStrategy, DefaultSimulationStrategy, DefaultRolloutStrategy
)


class MCTS:
    def __init__(self, iterations=1000, exploration=math.sqrt(2),
                 expansion_strategy: ExpansionStrategy = None,
                 simulation_strategy: SimulationStrategy = None):
        """
        Monte Carlo Tree Search (MCTS) parameters:
        :param iterations: int, number of MCTS iterations to perform
        :param exploration: float, exploration parameter (UCT constant), typically sqrt(2)
        :param expansion_strategy: ExpansionStrategy, strategy to expand nodes in the tree
        :param simulation_strategy: SimulationStrategy, strategy to perform rollouts/simulations
        """
        self.iterations = iterations
        self.exploration = exploration

        # Dependency Injection met defaults
        self.expansion_strategy = expansion_strategy or DefaultExpansionStrategy()

        # Als er geen simulatie strategie is, maak de default (die heeft intern weer rollout nodig)
        if simulation_strategy is None:
            self.simulation_strategy = DefaultSimulationStrategy(DefaultRolloutStrategy())
        else:
            self.simulation_strategy = simulation_strategy

    def selection(self, root):
        node = root
        state = deepcopy(root.state)

        # Zolang we kinderen hebben en alle zetten al eens geprobeerd zijn -> ga dieper
        while not node.untried_moves and node.children:
            node = node.best_child(self.exploration)
            state = state.make_move(node.move)
        return node, state

    def expansion(self, node):
        return self.expansion_strategy.expand(node)

    def simulation(self, state, player):
        return self.simulation_strategy.simulate(state, player)

    def backpropagation(self, node, reward):
        while node:
            node.visits += 1
            node.value += reward
            node = node.parent

    def search(self, initial_state, root: Optional[MCTSNode] = None):
        if root is None or root.state != initial_state:
            root = MCTSNode(initial_state)

        root_player = initial_state.current_player()

        # Check voor directe eindstaat
        if not root.untried_moves and not root.children:
            return -1, None

        for _ in range(self.iterations):
            # 1. Selection
            node, state = self.selection(root)

            # 2. Expansion
            if node.untried_moves:
                node = self.expansion(node)
                if node:  # Kan None zijn als expansion faalt
                    state = node.state

            # 3. Simulation
            reward = self.simulation(state, root_player)

            # 4. Backpropagation
            self.backpropagation(node, reward)

        if not root.children:
            return -1, None

        # Kies de zet met de meeste visits (robuster dan hoogste winrate)
        best_child = max(root.children, key=lambda c: c.visits)

        # Debug print
        # root.print_tree(max_depth=1) 

        return best_child.move, best_child