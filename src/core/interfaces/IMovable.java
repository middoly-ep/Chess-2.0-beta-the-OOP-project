package core.interfaces;

import core.engine.BoardManager;
import core.utils.MoveResult;

public interface IMovable {
	public MoveResult GetReachableSquares(BoardManager board);
}
