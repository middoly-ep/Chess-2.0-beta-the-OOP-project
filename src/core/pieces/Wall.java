package core.pieces;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.utils.Position;

public class Wall extends BasePiece {
	public Wall(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.WALL);
	}

	@Override
	public void OnBeingCaptured(BoardManager board, BasePiece attacker) {
		BasePiece capturingPiece = board.GetPieceAtPosition(this.position);
		if (capturingPiece == null) {
			capturingPiece = attacker;
		}
		if (capturingPiece != null) {
			capturingPiece.AddBuff(BuffType.PARALYZED);
		}
	}
}
