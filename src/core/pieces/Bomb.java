package core.pieces;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.interfaces.IStepMovable;
import core.kings.King;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Bomb extends BasePiece implements IStepMovable, IActivatable {
	
	protected Position[] explodePattern = java.util.Arrays.copyOf(
		    MoveDictionary.EIGHT_DIRECTIONS, 
		    MoveDictionary.EIGHT_DIRECTIONS.length + 1
		);
	
	public Bomb(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
		explodePattern[explodePattern.length - 1] = new Position(0, 0);
	}
	
	public Bomb(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.BOMB);
		explodePattern[explodePattern.length - 1] = new Position(0, 0);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
		res.capturableSquares.clear();
		return res;
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		List<Position> res = new ArrayList<>();
		res.add(this.position);
		return res;
	}
	
    private void Explode(BoardManager board) {
        int explosionRadius = 0;
        for (Position offset : this.explodePattern) {
            explosionRadius = Math.max(explosionRadius,
                    Math.max(Math.abs(offset.x), Math.abs(offset.y)));
        }
        board.NotifyExplosion(this.GetPosition(), explosionRadius, GetExplosionVisualScale());

        for (Position pos : this.explodePattern) {
            Position nextPosition = new Position(this.GetPosition().x + pos.x, this.GetPosition().y + pos.y);
            
            if (board.isValidSquare(nextPosition)) {
                BasePiece target = board.GetPieceAtPosition(nextPosition);
                if (target != null && !(target instanceof King) && target.GetColor() != this.GetColor()) {
                    board.AttackPiece(nextPosition, this, true);
                }
            }
        }
    }

    protected double GetExplosionVisualScale() {
        return 1.0;
    }

    @Override
    public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
        this.hp -= damage; 

        if (this.hp > 0 && (attacker == null || !attacker.HasBuff(BuffType.DEFUSE) || attacker == this)) {
            this.Explode(board);
        }

        return this.hp <= 0;
    }

    @Override
    public boolean OnActivate(BoardManager board, Position position) {
        board.AttackPiece(this.GetPosition(), this, true);
        
        return true;
    }
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		return null;
	}
	
	@Override
	public void OnBeingCaptured(BoardManager board, BasePiece attacker) {

	    if (attacker == null || !attacker.HasBuff(BuffType.DEFUSE) || attacker == this) {
	        this.Explode(board);
	    }
	    
	}
	
	@Override
	public int GetActivationLeft() {
		return -1;
	}

}
