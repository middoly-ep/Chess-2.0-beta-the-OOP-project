package core.pieces;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.interfaces.IFusable;
import core.interfaces.IStepMovable;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Orb extends BasePiece implements IStepMovable, IFusable, IActivatable {
	
	private static final byte[] mask = {
		0b0000, 0b0001, 0b0010, 0b0100, 0b1000
	};
	private byte absorbedMask;

	private static PieceType ResolvePieceType(int orbType) {
		switch (orbType) {
		case 1:
			return PieceType.ORB_NUMBER_1;
		case 2:
			return PieceType.ORB_NUMBER_2;
		case 3:
			return PieceType.ORB_NUMBER_3;
		case 4:
			return PieceType.ORB_NUMBER_4;
		default:
			return PieceType.ORB;
		}
	}

	private static byte ResolveMask(int orbType) {
		if (orbType >= 1 && orbType <= 4) return mask[orbType];
		return 0;
	}
	
	public Orb(Position position, boolean isWhite, int orbType) {
		super(1, position, isWhite, ResolvePieceType(orbType));
		absorbedMask = ResolveMask(orbType);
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
			int oldLevel = Integer.bitCount(oldMask);
			int level = Integer.bitCount(consumer.absorbedMask);
			if (oldLevel < 2 && level >= 2) {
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
	public boolean Capture(BoardManager board, Position target, boolean isShiftDown) {
		BasePiece targetPiece = board.GetPieceAtPosition(target);
		boolean isOrbFusionTarget = targetPiece instanceof Orb
				|| (targetPiece instanceof Mirror && ((Mirror) targetPiece).GetMirroredPiece() instanceof Orb);
		boolean isAllyTarget = targetPiece != null && targetPiece.GetColor() == this.isWhite;
		if (isOrbFusionTarget && isAllyTarget && targetPiece.CanBeCapturedBy(this)) {
			this.OnCapture(targetPiece);
			board.RemovePiece(this.position);
			board.RemovePiece(target);
			board.PlacePiece(target, this);
			board.NotifyOrbFusion(target);
			return true;
		}

		return IStepMovable.super.Capture(board, target, isShiftDown);
	}

	@Override
	public void OnFusion(BasePiece consumer, BoardManager board) {
		if (!(consumer instanceof Orb) || consumer.GetColor() != this.isWhite) return;
		Orb consumerOrb = (Orb) consumer;
		this.TryFusion(consumerOrb);
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		if (target.GetColor() != this.isWhite) return this;

		if (target instanceof Orb) {
			((Orb) target).TryFusion(this);
		} else if (target instanceof Mirror) {
			BasePiece mirroredPiece = ((Mirror) target).GetMirroredPiece();
			if (mirroredPiece instanceof Orb) {
				((Orb) mirroredPiece).TryFusion(this);
			}
		}
		return this;
	}

	@Override
	public BasePiece Clone() {
		BasePiece clone = super.Clone();
		
		((Orb) clone).absorbedMask = this.absorbedMask;
		
		
		return clone;
	}

	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		List<Position> res = new ArrayList<Position>();
		int level = Integer.bitCount(this.absorbedMask);
		if (level == 4) {
			res.add(this.position);
			return res;
		}
		
		return res;
	}
	

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		board.TriggerGameOver(this.isWhite);
		return true;
	}
	

	@Override
	public int GetActivationLeft() {
		return -1;
	}
	
	
}
