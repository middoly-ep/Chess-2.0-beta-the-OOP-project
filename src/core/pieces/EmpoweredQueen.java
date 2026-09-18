package core.pieces;

import core.interfaces.IShootable;
import core.pieces_list.PieceType;
import core.utils.Position;

public class EmpoweredQueen extends Queen implements IShootable {
	
	public EmpoweredQueen(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_QUEEN);
	}
}
