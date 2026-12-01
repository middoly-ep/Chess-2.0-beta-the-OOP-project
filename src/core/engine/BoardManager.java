package core.engine;

import java.util.ArrayList;
import java.util.List;

import core.enums.BuffType;
import core.interfaces.IGameOverListener;
import core.interfaces.IShootable;
import core.kings.King;
import core.pieces.BasePiece;
import core.pieces.EmpoweredBishop;
import core.pieces.EmpoweredKnight;
import core.pieces.EmpoweredPawn;
import core.pieces.EmpoweredQueen;
import core.pieces.EmpoweredRook;
import core.pieces.KingToken;
import core.pieces.Mirror;
import core.utils.Position;

public final class BoardManager {
	private BasePiece[][] board = new BasePiece[8][8];
	private BasePiece chosenPiece;

	private BasePiece lastCapturedBlackPiece;
	private BasePiece lastCapturedWhitePiece;
	
	private BasePiece pendingDeadKing;
	
	private List<IGameOverListener> gameOverListeners = new ArrayList<>();
	
	//GETTER & SETTER
	
	public void AddGameOverListener(IGameOverListener listener) {
		gameOverListeners.add(listener);
	}
	
	public void TriggerGameOver(boolean color) {
		for (IGameOverListener listener : gameOverListeners) {
			listener.OnGameOver(color);
		}
	}
	
	public BasePiece GetPieceAtPosition(Position position) {
		return board[position.x][position.y];
	}
	
	public List<Position> GetAllyPositions(boolean color){
		List<Position> res = new ArrayList<>();
		
		for (int x = 0; x < 8; x++) {
		for (int y = 0; y < 8; y++) {
			if (board[x][y] != null && board[x][y].GetColor() == color) {
				res.add(new Position(x, y));
			}
		}
		}
		
		return res;
	}
	
	public BasePiece GetChosenPiece() {
		return this.chosenPiece;
	}
	
	public BasePiece GetLastCapturedPiece(boolean color) {
		if (color) {
			return this.lastCapturedWhitePiece;
		} else {
			return this.lastCapturedBlackPiece;
		}
	}
	
	public void ClearLastCapturedPiece(boolean color) {
		if (color) {
			this.lastCapturedWhitePiece = null;
		} else {
			this.lastCapturedBlackPiece = null;
		}
	}
	
	public void SetChosenPiece(BasePiece piece) {
		this.chosenPiece = piece;
	}
	
	public List<Position> GetBlankSquares(){
		List<Position> res = new ArrayList<>();
		
		for (int x = 0; x < 8; x++) {
		for (int y = 0; y < 8; y++) {
			if (board[x][y] == null) {
				res.add(new Position(x, y));
			}
		}
		}
		
		return res;
	}
	
	public void PlacePiece(Position position, BasePiece piece) {
		if (isValidSquare(position)) {
			board[position.x][position.y] = piece; 
			piece.SetPosition(position);
		}
	}
	
	public void RebornKing(Position position) {
		if (pendingDeadKing != null && board[position.x][position.y] != null && board[position.x][position.y] instanceof KingToken) {
			pendingDeadKing.SetPosition(position);
			pendingDeadKing.Heal(1);
			this.PlacePiece(position, pendingDeadKing);
			pendingDeadKing = null;
		}
	}
	
	public void RemovePiece(Position position) {
		if (isValidSquare(position))
		board[position.x][position.y] = null; 
	}
	
	public void MovePiece(Position posA, Position posB) {
		BasePiece piece = board[posA.x][posA.y];
		if (piece != null) {
			piece.SetPosition(posB);
			this.RemovePiece(posA);
			this.PlacePiece(posB, piece);
			
		}
	}
	
	public boolean AttackPiece(Position position, BasePiece piece, boolean isShooting) {
		boolean attackerCanShoot = piece instanceof IShootable;
		if (piece != null && isValidSquare(piece.GetPosition())) {
			BasePiece boardPiece = GetPieceAtPosition(piece.GetPosition());
			if (boardPiece instanceof Mirror && ((Mirror) boardPiece).IsMirroredPiece(piece)) {
				piece = boardPiece;
			}
		}

	    BasePiece target = board[position.x][position.y];
	    if (target == null) return false;

	    BasePiece pristineTarget = target.Clone();

	    int damageToApply = 1;
	    if (piece != null && piece.HasBuff(BuffType.INSTAKILL)) {
	        damageToApply = target.GetHP(); 
	    }

	    if (target.TakeDamage(damageToApply, piece, this)) {
	        
	    	if (!(target instanceof King)) {
		        if (target.GetColor()) {
		            this.lastCapturedWhitePiece = target;
		        } else {
		            this.lastCapturedBlackPiece = target;
		        }
	    	}

	        BasePiece attacker = piece.OnCapture(pristineTarget);

	        this.RemovePiece(position);
	        
	        if (attacker != null && (!attackerCanShoot || !isShooting)) {
	            if (this.GetPieceAtPosition(piece.GetPosition()) == piece || this.GetPieceAtPosition(piece.GetPosition()) == attacker) {
					Position from = piece.GetPosition();
	                this.RemovePiece(from);
					if (attacker != piece) {
						piece.SetPosition(position);
					}
	                this.PlacePiece(position, attacker);
	            }
	        }

	        target.OnBeingCaptured(this, piece);
	        
	        if (target instanceof King) {
	        	this.pendingDeadKing = target;
	        	List<Position> tokenPositions = this.GetTokenPositions();
	        	if (tokenPositions.isEmpty()) {
	        		this.pendingDeadKing = null;
	        		this.TriggerGameOver(!target.GetColor());
	        	}
	        }

	        return true;
	    }
	    
	    return false;
	}
	
	public boolean IsKingPendingDeath() {
		return this.pendingDeadKing != null;
	}
	
	public void SwapPiece(Position positionA, Position positionB) {
		BasePiece pieceA = board[positionA.x][positionA.y];
		BasePiece pieceB = board[positionB.x][positionB.y];
		
		PlacePiece(positionA, pieceB);
		PlacePiece(positionB, pieceA);
		
		pieceA.SetPosition(positionB);
		pieceB.SetPosition(positionA);
		
	}
	
	public BasePiece GetKing(boolean color) {
		for (int x = 0; x < 8; x++) {
		for (int y = 0; y < 8; y++) {
			BasePiece currentPiece = board[x][y];
			if (currentPiece != null && currentPiece instanceof King && currentPiece.GetColor() == color) {
				return currentPiece;
			}
		}
		}
		return null;
	}
	
	//OTHERS
	public boolean isValidSquare(Position position) {
		return position.x >= 0 && position.x < 8 && position.y >= 0 && position.y < 8;
	}
	
	public void UpgradeClassicPiece(boolean color) {
		for (int x = 0; x < 8; x++) {
		for (int y = 0; y < 8; y++) {
			if (board[x][y] != null && board[x][y].GetColor() == color) {
				Position pos = new Position(x, y);
				switch (board[x][y].GetPieceType()) {
					case PAWN:
						this.PlacePiece(pos, new EmpoweredPawn(pos, color));
						break;
					case KNIGHT:
						this.PlacePiece(pos, new EmpoweredKnight(pos, color));
						break;
					case BISHOP:
						this.PlacePiece(pos, new EmpoweredBishop(pos, color));
						break;
					case ROOK:
						this.PlacePiece(pos, new EmpoweredRook(pos, color));
						break;
					case QUEEN:
						this.PlacePiece(pos, new EmpoweredQueen(pos, color));
						break;
					default:
						break;
				}
			}
		}
		}
	}
	
	public List<Position> GetTokenPositions() {
		if (pendingDeadKing == null) return new ArrayList<>();
		boolean color = pendingDeadKing.GetColor();
		List<Position> res = new ArrayList<>();
		
		for (int x = 0; x < 8; x++) {
		for (int y = 0; y < 8; y++) {
			BasePiece piece = board[x][y];
			if (piece != null && piece instanceof KingToken && piece.GetColor() == color) {
				res.add(new Position(x, y));
			}
		}
		}
		
		return res;
	}
	
	public void PushPiece(boolean color) {
		int startX = color ? 7 : 0;
		int endX = color ? -1 : 8;
		int step = color ? -1 : 1;
		
		for (int y = 0; y < 8; y++) {
			int targetX = startX;

			while (this.isValidSquare(new Position(targetX, y)) 
			       && this.GetPieceAtPosition(new Position(targetX, y)) != null 
			       && this.GetPieceAtPosition(new Position(targetX, y)).GetColor() != color) {
			    targetX += step;
			}
			
			for (int x = startX; x != endX; x += step) {
				BasePiece piece = this.GetPieceAtPosition(new Position(x, y));
				
				if (piece != null && piece.GetColor() == color) {
					this.MovePiece(new Position(x, y), new Position(targetX, y));
				
				do {
					targetX += step;
				} while (this.isValidSquare(new Position(targetX, y)) 
						 && this.GetPieceAtPosition(new Position(targetX, y)) != null
						 && this.GetPieceAtPosition(new Position(targetX, y)).GetColor() != color);
				}
			}
		}
	}
	
    public void UpdateMirrors(BasePiece lastActionPiece) {
        if (lastActionPiece == null) return;
        
        boolean mirrorColor = !lastActionPiece.GetColor();
		BasePiece copySource;
		if (lastActionPiece instanceof Mirror){
			copySource = ((Mirror) lastActionPiece).CloneMirroredPiece();
		}
		else copySource = lastActionPiece;
		if (copySource == null) return;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                BasePiece piece = board[i][j];
                
                if (piece != null && piece.GetColor() == mirrorColor && piece instanceof Mirror) {
					BasePiece mirroredPiece = copySource.Clone();
					mirroredPiece.RemoveBuff(BuffType.MIRRORED);
					mirroredPiece.SetColor(mirrorColor);
					mirroredPiece.SetPosition(new Position(i, j));
                    ((Mirror) piece).SetMirroredPiece(mirroredPiece);
                }
            }
        }
    }
}
