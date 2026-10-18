package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IFusable;
import core.interfaces.IStepMovable;
import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Orb extends BasePiece implements IStepMovable, IFusable {
	
	private static final byte[] mask = {
		0b0000, 0b0001, 0b0010, 0b0100, 0b1000
	};
	private byte absorbedMask;
	
	public Orb(Position position, boolean isWhite, int orbType) {
		PieceType type;
		switch (orbType) {
		case 1:
			type = PieceType.ORB_NUMBER_1;
			break;
		case 2:
			type = PieceType.ORB_NUMBER_2;
			break;
		case 3:
			type = PieceType.ORB_NUMBER_3;
			break;
		case 4:
			type = PieceType.ORB_NUMBER_4;
			break;
		default:
			type = PieceType.ORB;
			break;
		}
		super(1, position, isWhite, type);
		absorbedMask = mask[orbType];
	}
	
	@Override
	public String GetSpriteName() {
	    StringBuilder name = new StringBuilder(this.isWhite ? "W_ORB_" : "B_ORB_");
	    
	    for (int i = 1; i <= 4; i++) {
	    	if ((this.absorbedMask & mask[i]) != 0) name.append(Integer.toString(i));
	    }
	    
	    name.append(".png");
	    return name.toString(); 
	}
	
	private void TryFusion(Orb consumer) {
		byte oldMask = consumer.absorbedMask;
		consumer.absorbedMask |= this.absorbedMask;
		
		if (consumer.absorbedMask != oldMask) {
			int level = Integer.bitCount(consumer.absorbedMask);
			if (level == 2) {
				consumer.Heal(1);
			}
			else if (level == 4) {
				consumer.AddBuff(BuffType.EXODIA_WIN);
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
		this.TryFusion(consumerOrb);
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		if (target instanceof Orb) {
			Orb targetOrb = (Orb) target;
			this.TryFusion(targetOrb);
		}
		return target;
	}

	@Override
	public BasePiece Clone() {
		BasePiece clone = super.Clone();
		
		((Orb) clone).absorbedMask = this.absorbedMask;
		
		
		return clone;
	}

}
