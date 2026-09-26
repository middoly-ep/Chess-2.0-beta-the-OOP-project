package core.pieces;

import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.Position;

public class Mirror extends BasePiece{
	
	public Mirror(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.MIRROR);
		this.activeBuffs.add(BuffType.MIRRORED);
	}

}
