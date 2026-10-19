package core.pieces;

import core.enums.PieceType;
import core.interfaces.IShootable;
import core.utils.Position;

public class EmpoweredRook extends Rook implements IShootable {
	
	public EmpoweredRook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_ROOK);
	}
}
