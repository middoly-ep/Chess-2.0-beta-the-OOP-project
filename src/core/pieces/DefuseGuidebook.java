package core.pieces;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IFusable;
import core.utils.Position;

public class DefuseGuidebook extends BasePiece implements IFusable{
	
	public DefuseGuidebook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.DEFUSE_GUIDEBOOK);
	}
	
	@Override
	public void OnFusion(BasePiece consumer, BoardManager board) {
		consumer.AddBuff(BuffType.DEFUSE);
		board.NotifyConsumable(this.position);
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		return true;
	}
}
