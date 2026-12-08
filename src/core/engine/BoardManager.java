package core.engine;

import java.util.ArrayList;
import java.util.List;

import core.interfaces.IBoardEffectListener;
import core.interfaces.IGameOverListener;
import core.kings.King;
import core.pieces.BasePiece;
import core.utils.Position;

public final class BoardManager {
	private BasePiece[][] board = new BasePiece[8][8];
	private BasePiece chosenPiece;
	private final KingManager kingManager;
	private final CaptureResolver captureResolver;
	private final BoardSpecialEffectResolver specialEffectResolver;
	private IBoardEffectListener effectListener;

	public BoardManager() {
		this.kingManager = new KingManager(this);
		this.captureResolver = new CaptureResolver(this);
		this.specialEffectResolver = new BoardSpecialEffectResolver(this);
	}
	
	//GETTER & SETTER
	
	public void AddGameOverListener(IGameOverListener listener) {
		kingManager.AddGameOverListener(listener);
	}
	
	public void TriggerGameOver(boolean color) {
		kingManager.TriggerGameOver(color);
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
		return captureResolver.GetLastCapturedPiece(color);
	}
	
	public void ClearLastCapturedPiece(boolean color) {
		captureResolver.ClearLastCapturedPiece(color);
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
		kingManager.RebornKing(position);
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
		return captureResolver.AttackPiece(position, piece, isShooting);
	}

	public void SetEffectListener(IBoardEffectListener listener) {
		this.effectListener = listener;
	}

	public void NotifyShot(Position origin, Position target) {
		if (effectListener != null) {
			effectListener.OnShot(origin, target);
		}
	}

	public void NotifyMove(Position origin, Position target) {
		if (effectListener != null) {
			effectListener.OnMove(origin, target);
		}
	}

	public void NotifyCapture(Position target) {
		if (effectListener != null) {
			effectListener.OnCapture(target);
		}
	}

	public void NotifyOrbFusion(Position target) {
		if (effectListener != null) {
			effectListener.OnOrbFusion(target);
		}
	}

	public void NotifyEaterFeed(Position position) {
		if (effectListener != null) {
			effectListener.OnEaterFeed(position);
		}
	}

	public void NotifyConsumable(Position position) {
		if (effectListener != null) {
			effectListener.OnConsumable(position);
		}
	}

	public void NotifyExplosion(Position center, int radius) {
		NotifyExplosion(center, radius, 1.0);
	}

	public void NotifyExplosion(Position center, int radius, double visualScale) {
		if (effectListener != null) {
			effectListener.OnExplosion(center, radius, visualScale);
		}
	}

	public void NotifySummon(Position position) {
		if (effectListener != null) {
			effectListener.OnSummon(position);
		}
	}

	public void NotifySlash(Position origin, int forwardDirection) {
		if (effectListener != null) {
			effectListener.OnSlash(origin, forwardDirection);
		}
	}

	public void NotifySacrifice(Position position) {
		if (effectListener != null) {
			effectListener.OnSacrifice(position);
		}
	}

	public void NotifyNuke(Position center, int radius) {
		if (effectListener != null) {
			effectListener.OnNuke(center, radius);
		}
	}

	public void NotifyShockwave(int forwardDirection) {
		if (effectListener != null) {
			effectListener.OnShockwave(forwardDirection);
		}
	}

	public void NotifySwap(Position firstPosition, Position secondPosition) {
		if (effectListener != null) {
			effectListener.OnSwap(firstPosition, secondPosition);
		}
	}

	public void NotifyBlackHole(Position center) {
		if (effectListener != null) {
			effectListener.OnBlackHole(center);
		}
	}
	
	public boolean IsKingPendingDeath() {
		return kingManager.IsKingPendingDeath();
	}

	public void HandleKingDefeat(BasePiece king) {
		kingManager.HandleKingDefeat(king);
	}

	public long GetLastCapturedPieceVersion(boolean color) {
		return captureResolver.GetLastCapturedPieceVersion(color);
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
		specialEffectResolver.UpgradeClassicPiece(color);
	}
	
	public List<Position> GetTokenPositions() {
		return kingManager.GetTokenPositions();
	}
	
	public void PushPiece(boolean color) {
		specialEffectResolver.PushPiece(color);
	}
	
	public void UpdateMirrors(BasePiece lastActionPiece) {
		specialEffectResolver.UpdateMirrors(lastActionPiece);
	}
}
