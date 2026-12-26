package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.pieces.Cannon;
import core.utils.MoveResult;
import core.utils.Position;

public interface IMovable {
	public MoveResult GetReachableSquares(BoardManager board);
	
	default public boolean Move(BoardManager board, Position position) {
		BasePiece piece = (BasePiece) this;
		Position origin = new Position(piece.GetPosition().x, piece.GetPosition().y);
		board.MovePiece(origin, position);
		board.NotifyMove(origin, position);
		return true;
	}
	
	default public boolean Capture(BoardManager board, Position target, boolean isShiftDown) {
		BasePiece attacker = (BasePiece) this;
		boolean isShooting = isShiftDown && attacker instanceof IShootable;
		if (attacker instanceof Cannon) {
			isShooting = true;
		}
		if (isShooting) {
			board.NotifyShot(attacker.GetPosition(), target);
		}
		board.AttackPiece(target, attacker, isShooting);
		return true;
	}
}
