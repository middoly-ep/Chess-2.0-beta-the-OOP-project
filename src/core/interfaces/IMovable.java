package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.pieces.Cannon;
import core.utils.MoveResult;
import core.utils.Position;

public interface IMovable {
	public MoveResult GetReachableSquares(BoardManager board);
	default public boolean Move(BoardManager board, Position position) {
		board.MovePiece( ((BasePiece)this).GetPosition(), position);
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
