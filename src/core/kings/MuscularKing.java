package core.kings;

import core.lists.PieceType;
import core.utils.Position;

public class MuscularKing extends King {
	
	public MuscularKing(Position position, boolean isWhite) {
		super(3, position, isWhite, PieceType.MUSCULAR_KING);
	}
}
