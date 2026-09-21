package core.pieces;

import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.Position;

public class NuclearBomb extends Bomb {

	public NuclearBomb(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.NUCLEAR_BOMB);
		this.explodePattern = MoveDictionary.STAR_SQUARES;
	}
}
