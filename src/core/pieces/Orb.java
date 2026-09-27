package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IFusable;
import core.interfaces.IStepMovable;
import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public abstract class Orb extends BasePiece implements IStepMovable, IFusable {
	
	private static final byte[] mask = {
		0b0000, 0b0001, 0b0010, 0b0100, 0b1000
	};
	private byte absorbedMask;
	
	public Orb(int hp, Position position, boolean isWhite, PieceType pieceType, int orbType) {
		super(hp, position, isWhite, pieceType);
		absorbedMask = mask[orbType];
	}
	
	private void TryFusion(byte consumerMask) {
		byte oldMask = this.absorbedMask;
		this.absorbedMask |= consumerMask;
		
		if (this.absorbedMask != oldMask) {
			int level = Integer.bitCount(absorbedMask);
			if (level == 2) {
				this.Heal(1);
			}
			else if (level == 4) {
				this.AddBuff(BuffType.EXODIA_WIN);
			}
		}
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		Position[] moves;
		int level = Integer.bitCount(this.absorbedMask);
		if (level >= 3) moves = MoveDictionary.STAR_SQUARES;
		else moves = MoveDictionary.EIGHT_DIRECTIONS;
		return IStepMovable.super.GetReachableSquares(board, moves);
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		if (piece.GetColor() != this.isWhite) return true;
		
		return piece instanceof Orb;
	}

	@Override
	public void OnFusion(BasePiece consumer, BoardManager board) {
		if (!(consumer instanceof Orb)) return;
		Orb consumerOrb = (Orb) consumer;
		consumerOrb.TryFusion(this.absorbedMask);
	}

}
