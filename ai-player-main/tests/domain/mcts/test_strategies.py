import pytest
from unittest.mock import MagicMock, patch

from domain.services.mcts.strategies import DefaultExpansionStrategy, DefaultRolloutStrategy
from domain.services.mcts.node import MCTSNode


# --- Expansion Strategy Tests ---

def create_mock_state():
    mock_state = MagicMock()
    mock_state.make_move = MagicMock()
    return mock_state


def test_expand_creates_child_node():
    state = create_mock_state()
    node = MCTSNode(state=state)
    node.untried_moves = [3, 5, 7]

    new_state = MagicMock()
    state.make_move.return_value = new_state

    strategy = DefaultExpansionStrategy()

    with patch("random.choice", return_value=5):
        child = strategy.expand(node)

    assert child is not None
    assert child.move == 5
    assert child.state == new_state
    assert child in node.children


def test_expand_returns_none_if_no_untried_moves():
    state = create_mock_state()
    node = MCTSNode(state=state)
    node.untried_moves = []  # Leeg

    strategy = DefaultExpansionStrategy()
    assert strategy.expand(node) is None


# --- Rollout Strategy Tests ---

def mock_state_rollout(legal_moves, current_player):
    state = MagicMock()
    state.current_player.return_value = current_player
    state.legal_move.return_value = legal_moves
    return state


def test_selects_winning_move():
    state = mock_state_rollout([1, 2, 3], current_player=1)
    win_state = MagicMock()
    win_state.result.return_value = 1

    # Als move 2 is -> win, anders niets
    state.make_move.side_effect = lambda m: win_state if m == 2 else MagicMock()

    strategy = DefaultRolloutStrategy()
    result = strategy.select_move(state)
    assert result == 2


def test_blocks_opponent_winning_move():
    state = mock_state_rollout([4, 5, 6], current_player=-1)
    # Tegenstander is 1. Move 5 zorgt dat 1 wint -> dus blokkeren!
    block_state = MagicMock()
    block_state.result.return_value = 1  # Winst voor speler 1

    state.make_move.side_effect = lambda m: block_state if m == 5 else MagicMock()

    strategy = DefaultRolloutStrategy()
    result = strategy.select_move(state)
    assert result == 5