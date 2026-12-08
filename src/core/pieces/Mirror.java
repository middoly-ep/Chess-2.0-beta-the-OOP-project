package core.pieces;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.interfaces.IMovable;
import core.utils.MoveResult;
import core.utils.Position;

public class Mirror extends BasePiece implements IActivatable, IMovable {
	private BasePiece mirroredPiece;
	
	@Override
	public void SetPosition(Position position) {
		super.SetPosition(position);
		if (mirroredPiece != null) {
			mirroredPiece.SetPosition(position);
		}
	}

	@Override
	public void SetColor(boolean color) {
		super.SetColor(color);
		if (mirroredPiece != null) {
			mirroredPiece.SetColor(color);
		}
	}
	
	public Mirror(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.MIRROR);
		this.activeBuffs.add(BuffType.MIRRORED);
	}
	
	public void SetMirroredPiece(BasePiece piece) {
		boolean isParalyzed = super.HasBuff(BuffType.PARALYZED)
				|| (piece != null && piece.HasBuff(BuffType.PARALYZED));
		this.mirroredPiece = piece;
		this.activeBuffs.clear();
		this.activeBuffs.add(BuffType.MIRRORED);
		if (isParalyzed) {
			this.activeBuffs.add(BuffType.PARALYZED);
		}
		if (mirroredPiece != null) {
			mirroredPiece.SetPosition(this.position);
			mirroredPiece.SetColor(this.isWhite);
		}
	}

	public BasePiece CloneMirroredPiece() {
		if (mirroredPiece == null) return null;
		BasePiece clone = mirroredPiece.Clone();
		clone.RemoveBuff(BuffType.MIRRORED);
		clone.RemoveBuff(BuffType.PARALYZED);
		return clone;
	}

	BasePiece GetMirroredPiece() {
		return mirroredPiece;
	}

	public boolean IsMirroredPiece(BasePiece piece) {
		return mirroredPiece == piece;
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		if (mirroredPiece != null) {
	        return mirroredPiece.CanBeCapturedBy(piece);
	    }
	    return super.CanBeCapturedBy(piece);
	}

	@Override
	public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
		if (mirroredPiece != null) {
	        return mirroredPiece.TakeDamage(damage, attacker, board);
	    }
	    return super.TakeDamage(damage, attacker, board);
	}

	@Override
	public void Heal(int amount) {
		if (mirroredPiece != null) {
	        mirroredPiece.Heal(amount);
	    } else {
	        super.Heal(amount);
	    }
	}

	@Override
	public int GetHP() {
		if (mirroredPiece != null) {
			return mirroredPiece.GetHP();
		}
		return super.GetHP();
	}

	@Override
	public void AddBuff(BuffType buff) {
		if (buff == BuffType.MIRRORED || buff == BuffType.PARALYZED) {
			super.AddBuff(buff);
			return;
		}
		if (mirroredPiece != null) {
			mirroredPiece.AddBuff(buff);
		} else {
			super.AddBuff(buff);
		}
	}

	@Override
	public void RemoveBuff(BuffType buff) {
		super.RemoveBuff(buff);
		if (buff == BuffType.PARALYZED) {
			return;
		}
		if (mirroredPiece != null) {
	        mirroredPiece.RemoveBuff(buff);
	    }
	}

	@Override
	public boolean HasBuff(BuffType buff) {
		if (buff == BuffType.MIRRORED) {
			return true;
		}
		if (buff == BuffType.PARALYZED) {
			return super.HasBuff(buff);
		}
		return mirroredPiece != null ? mirroredPiece.HasBuff(buff) : super.HasBuff(buff);
	}

	@Override
	public PieceType GetPieceType() {
		if (mirroredPiece != null) {
	        return mirroredPiece.GetPieceType();
	    }
	    return super.GetPieceType();
	}

	@Override
	public String GetSpriteName() {
		if (mirroredPiece != null) {
	        return mirroredPiece.GetSpriteName();
	    }
	    return super.GetSpriteName();
	}

	@Override
	public void OnSpawn(BoardManager board) {
		if (mirroredPiece != null) {
	        mirroredPiece.OnSpawn(board);
	    } else {
	        super.OnSpawn(board);
	    }
	}

	@Override
	public BasePiece OnCapture(BasePiece target) {
		if	 (mirroredPiece != null) {
			
	        BasePiece res = mirroredPiece.OnCapture(target);
	        if (res == mirroredPiece) {
	            return this;
	        } else {
	            return res;
	        }
	    }
	    return super.OnCapture(target);
	}

	@Override
	public void OnMoveEnd(BoardManager board) {
		if (mirroredPiece != null) {
	        mirroredPiece.OnMoveEnd(board);
	    } else {
	        super.OnMoveEnd(board);
	    }
	}

	@Override
	public void OnBeingCaptured(BoardManager board, BasePiece attacker) {
		if (mirroredPiece != null) {
	        mirroredPiece.OnBeingCaptured(board, attacker);
	    } else {
	        super.OnBeingCaptured(board, attacker);
	    }
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		if (mirroredPiece != null && mirroredPiece instanceof IActivatable) {
	        return ((IActivatable)mirroredPiece).GetValidActivationSquares(board);
	    }
	    return new ArrayList<>();
	}
	
	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (mirroredPiece != null && mirroredPiece instanceof IActivatable) {
	        return ((IActivatable)mirroredPiece).OnActivate(board, position);
	    }
	    return false;
	}

	@Override
	public int GetActivationLeft() {
		if (mirroredPiece != null && mirroredPiece instanceof IActivatable) {
	        return ((IActivatable)mirroredPiece).GetActivationLeft();
	    }
		return -1;
	}

	@Override
	public BasePiece Clone() {
	    Mirror clone = (Mirror) super.Clone();
	    clone.mirroredPiece = null;
	    return clone;
	}
	
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		if (mirroredPiece != null && mirroredPiece instanceof IMovable) {
	        return ((IMovable)mirroredPiece).GetReachableSquares(board);
	    }
	    return new MoveResult();
	}
	
	@Override
	public boolean Move(BoardManager board, Position position) {
		if (mirroredPiece instanceof IMovable) {
	        return ((IMovable)mirroredPiece).Move(board, position);
	    }
	    return false;
	}
	
	@Override
	public boolean Capture(BoardManager board, Position target, boolean isShiftDown) {
		if (mirroredPiece instanceof IMovable) {
	        return ((IMovable)mirroredPiece).Capture(board, target, isShiftDown);
	    }
	    return false;
	}
}
