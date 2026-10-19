package core.pieces;

import core.enums.PieceType;
import core.utils.Position;

public class LuckyPiece extends BasePiece {
	
	public LuckyPiece(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.LUCKY_PIECE);
	}
}
