package core.kings;

import core.engine.BoardManager;
import core.lists.PieceType;
import core.utils.Position;

public class EmpowererKing extends King {
	public EmpowererKing(Position position, boolean isWhite, BoardManager board) {
		super(1, position, isWhite, PieceType.EMPOWERER_KING);
	}
	
	@Override
	public void OnSpawn(BoardManager board) {
		board.UpgradeClassicPiece(this.isWhite);
	}
}
