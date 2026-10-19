package core.pieces;

import core.enums.PieceType;
import core.utils.Position;

public class NestedBomb extends Bomb {
	public NestedBomb(Position position, boolean isWhite) {
		super(2, position, isWhite, PieceType.NESTED_BOMB);
	}
}
