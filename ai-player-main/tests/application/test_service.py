import pytest
from application.service import PlayerService

# We maken een instantie om de methoden te testen
service = PlayerService()

def test_convert_board_state_valid_3x3():
    board = [
        ["0", "1", "-1"],
        ["1", "0", "-1"],
        ["-1", "1", "0"]
    ]
    expected = [
        [0, 1, -1],
        [1, 0, -1],
        [-1, 1, 0]
    ]
    # We roepen de private method aan (dat mag in Python tests)
    result = service._convert_board(board)
    assert result == expected

def test_convert_board_state_wrong_row_count():
    board_too_few = [["0", "0", "0"], ["1", "1", "1"]]
    with pytest.raises(ValueError) as excinfo:
        service._convert_board(board_too_few)
    assert "Board must be 3x3" in str(excinfo.value)

def test_convert_board_state_wrong_sign():
    board_with_x = [["X", "0", "0"], ["0", "0", "0"], ["0", "0", "0"]]
    with pytest.raises(ValueError) as excinfo:
        service._convert_board(board_with_x)
    assert "Board must contain valid integers" in str(excinfo.value)

def test_index_to_row_col():
    assert service._index_to_row_col(0) == (0, 0)
    assert service._index_to_row_col(4) == (1, 1)
    assert service._index_to_row_col(8) == (2, 2)

def test_parse_player_valid():
    assert service._parse_player("1") == 1
    assert service._parse_player("-1") == -1

def test_parse_player_invalid():
    with pytest.raises(ValueError):
        service._parse_player("2")
    with pytest.raises(ValueError):
        service._parse_player("X")