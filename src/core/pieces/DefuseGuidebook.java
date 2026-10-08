package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IFusable;
import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.Position;

public class DefuseGuidebook extends BasePiece implements IFusable{
	
	public DefuseGuidebook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.DEFUSE_GUIDEBOOK);
	}
	
	@Override
	public void OnFusion(BasePiece consumer, BoardManager board) {
		consumer.AddBuff(BuffType.DEFUSE);
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		return true;
	}
}
