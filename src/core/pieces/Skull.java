package core.pieces;

import java.util.List;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.utils.Position;

public class Skull extends BasePiece implements IActivatable {
	
	public Skull(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.SKULL);
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		List<Position> res = board.GetAllyPositions(this.isWhite);
		res.remove(this.position);
		return res;
	}
	
	@Override
	public boolean OnActivate(BoardManager board, Position position) {
	    BasePiece target = board.GetPieceAtPosition(position);
	    if (target != null) {
	        target.AddBuff(BuffType.INSTAKILL);
	        board.NotifyConsumable(this.position);
	        board.RemovePiece(this.position);
	    }
	    
	    return true;
	}

	@Override
	public int GetActivationLeft() {
		return -1;
	}
}
