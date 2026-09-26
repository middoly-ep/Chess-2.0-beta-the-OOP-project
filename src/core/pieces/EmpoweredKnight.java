package core.pieces;

import core.lists.PieceType;
import core.utils.Position;

public class EmpoweredKnight extends Knight{
	
	public EmpoweredKnight(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_KNIGHT);
	}
	
}
