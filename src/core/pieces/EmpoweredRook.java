package core.pieces;

import core.interfaces.IShootable;
import core.pieces_list.PieceType;
import core.utils.Position;

public class EmpoweredRook extends Rook implements IShootable {
	
	public EmpoweredRook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_ROOK);
	}
}
