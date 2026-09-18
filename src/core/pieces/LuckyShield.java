package core.pieces;

import core.pieces_list.PieceType;
import core.utils.Position;

public class LuckyShield extends Shield{
	
	public LuckyShield(Position position, boolean isWhite) {
		super(java.util.concurrent.ThreadLocalRandom.current().nextInt(1, 7), position, isWhite, PieceType.LUCKY_SHIELD);
	}
}
