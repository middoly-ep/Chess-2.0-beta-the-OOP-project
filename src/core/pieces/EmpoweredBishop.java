package core.pieces;

import core.interfaces.IShootable;
import core.pieces_list.PieceType;
import core.utils.Position;

public class EmpoweredBishop extends Bishop implements IShootable {
	
	public EmpoweredBishop(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_BISHOP);
	}
}
