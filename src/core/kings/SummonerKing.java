package core.kings;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import core.engine.BoardManager;
import core.engine.Factory;
import core.engine.PiecePoolManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.pieces.Pawn;
import core.utils.Position;

public class SummonerKing extends King implements IActivatable {
	
	private final PiecePoolManager piecePool;
	private int activationLeft;

	public SummonerKing(Position position, boolean isWhite) {
		this(position, isWhite, new PiecePoolManager());
	}

	public SummonerKing(Position position, boolean isWhite, PiecePoolManager piecePool) {
		super(1, position, isWhite, PieceType.SUMMONER_KING);
		this.piecePool = piecePool;
		activationLeft = 5;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (this.activationLeft <= 0) return new ArrayList<>();
		
		return board.GetBlankSquares();
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		
		PieceType chosenType = piecePool.RollPiece(this.isWhite);
		BasePiece chosenPiece = Factory.MakePiece(chosenType, position, this.isWhite, piecePool);
		board.PlacePiece(position, chosenPiece);
		board.NotifySummon(position);
		
		if (chosenPiece instanceof Pawn) {
			((Pawn) chosenPiece).CheckPromotion(board);
		}
		activationLeft--;
		
		return true;
	}

	@Override
	public int GetActivationLeft() {
		return this.activationLeft;
	}
	
	@Override
	public BasePiece Clone() {
		SummonerKing clone = new SummonerKing(
				new Position(this.position.x, this.position.y), this.isWhite, this.piecePool);
		clone.hp = this.hp;
		if (this.activeBuffs != null) {
			clone.activeBuffs = EnumSet.copyOf(this.activeBuffs);
		} else {
			clone.activeBuffs = null;
		}
		clone.activationLeft = this.activationLeft;
		return clone;
	}

}
