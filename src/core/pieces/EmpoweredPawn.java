package core.pieces;

import core.interfaces.ISwappable;
import core.pieces_list.PieceType;
import core.utils.Position;

public class EmpoweredPawn extends Pawn implements ISwappable {
	
	public EmpoweredPawn(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_PAWN);
	}
}
