package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.utils.Position;

public class ThreeHeadedPawn extends Pawn {
	public ThreeHeadedPawn(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.THREE_HEADED_PAWN);
	}
	
	@Override
	public void OnMoveEnd(BoardManager board) {
		// Sweep attack: same forward direction as Pawn movement.
		int direction;
		if (this.isWhite) direction = -1;
		else direction = 1;
		
		board.NotifySlash(this.position, direction);

		Position[] AttackedSquares = {
			new Position(this.position.x + direction, this.position.y - 1),
			new Position(this.position.x + direction, this.position.y),
			new Position(this.position.x + direction, this.position.y + 1),
		};
		
		for (Position pos : AttackedSquares) {
			if (!board.isValidSquare(pos)) continue;
			BasePiece target = board.GetPieceAtPosition(pos);
			if (target != null && target.CanBeCapturedBy(this)) {
				board.AttackPiece(pos, this, true);
			}
		}

		super.OnMoveEnd(board);
	}
}
