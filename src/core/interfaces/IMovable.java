package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public interface IMovable {
	public MoveResult GetReachableSquares(BoardManager board);
	default public boolean Move(BoardManager board, Position position) {
		board.MovePiece( ((BasePiece)this).GetPosition(), position);
		return true;
	}
	
	default public boolean Capture(BoardManager board, Position target, boolean isShiftDown) {
		board.AttackPiece(target, (BasePiece) this, isShiftDown);
		return true;
	}
}
