package core.pieces;

import core.pieces_list.PieceType;
import core.utils.Position;

public class Wall extends BasePiece {
	public Wall(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.WALL);
	}
}
