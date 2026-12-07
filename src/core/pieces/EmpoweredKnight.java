package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.utils.Position;

public class EmpoweredKnight extends Knight{
	
	int movesLeft;
	
	public EmpoweredKnight(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_KNIGHT);
		movesLeft = 2;
	}
	
	private boolean ConsumeMove() {
		movesLeft--;
		
		if (movesLeft > 0) return false;
		
		movesLeft = 2;
		return true;
	}
	
	@Override
	public boolean Move(BoardManager board, Position position) {
		Position origin = new Position(this.GetPosition().x, this.GetPosition().y);
		board.MovePiece(origin, position);
		board.NotifyMove(origin, position);

		return ConsumeMove();
	}
	
	@Override
	public boolean Capture(BoardManager board, Position target, boolean isShiftDown) {
		board.AttackPiece(target, this, false);

		return ConsumeMove();
	}
	
}
