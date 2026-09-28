package core.pieces;

import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IActivatable;
import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.Position;

public class Skull extends BasePiece implements IActivatable {
	
	public Skull(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.SKULL);
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		return board.GetAllyPositions(this.isWhite);
	}
	
	@Override
	public void OnActivate(BoardManager board, Position position) {
	    BasePiece target = board.GetPieceAtPosition(position);
	    if (target != null) {
	        target.AddBuff(BuffType.INSTAKILL);
	        board.RemovePiece(this.position);
	    }
	}
}
