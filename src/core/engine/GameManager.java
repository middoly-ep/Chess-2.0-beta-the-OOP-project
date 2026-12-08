package core.engine;

import java.util.ArrayList;
import java.util.List;

import core.audio.GameAudio;
import core.enums.BuffType;
import core.enums.GameState;
import core.interfaces.IGameOverListener;
import core.pieces.BasePiece;
import core.ui.BoardPanel;
import core.utils.Position;

public class GameManager implements IGameOverListener {
	
	private GameState currentState;
	private BoardManager board;
	private boolean isWhiteTurn;
	private int blackAvailableSwaps;
	private BoardPanel boardPanel;
	private boolean isSkillLocked;
	private GameState lastState;
	private long capturedPieceVersionAtTurnStart;
	private final PiecePoolManager piecePool;
	private final TurnActionExecutor turnActionExecutor;
	
	public GameManager() {
		this(new PiecePoolManager());
	}

	public GameManager(PiecePoolManager piecePool) {
		this.piecePool = piecePool;
		this.board = new BoardManager();
		this.turnActionExecutor = new TurnActionExecutor(this.board);
		this.boardPanel = new BoardPanel(this.board);
		this.board.SetEffectListener(this.boardPanel);
		this.isWhiteTurn = false;
		this.ChangeState(GameState.INITIALIZING);
		this.blackAvailableSwaps = 1;
		this.board.AddGameOverListener(this);
	}
	
	//GETTER & SETTER
	public BoardPanel GetBoardPanel() {
		return this.boardPanel;
	}
	
	public BoardManager GetBoard() {
		return this.board;
	}
	
	private void ChangeTurn() {
		this.isWhiteTurn = !this.isWhiteTurn;
	}
	
	//GAME CONTROL
	public void HandleBoardClick(Position position, boolean isShiftDown, boolean activateSkill) {	
		
		switch (this.currentState) {
			case BLACK_INITIAL_SWAP:
				this.HandleBlackInitialSwap(position);
				break;
			case IDLE:
				this.HandleIdleState(position);
				break;
			case SELECTED_PIECE:
				this.HandleSelectedPieceState(position, isShiftDown, activateSkill);
				break;
			case CHOOSING_TARGET:
				HandleChoosingTargetState(position);
				break;
			case CHOOSING_TOKEN:
				HandleChoosingTokenState(position);
				break;
			default:
				break;
		}
	}
	
	private void HandleChoosingTokenState(Position position) {
		List<Position> tokenPositions = this.board.GetTokenPositions();
		if (tokenPositions == null) {
			this.ChangeState(this.lastState);
			return;
		}
		
		if (tokenPositions.contains(position)) {
			this.board.RebornKing(position);
			this.ChangeState(this.lastState);
		}
	}
	
	private void HandleChoosingTargetState(Position position) {
		boardPanel.repaint();
		
	    BasePiece chosenPiece = this.board.GetChosenPiece();
	    if (chosenPiece == null) {
	        this.ChangeState(GameState.IDLE);
	        return;
	    }

		List<BasePiece> paralyzedPieces = GetParalyzedPieces(chosenPiece.GetColor());
		TurnActionExecutor.ActionResult result =
				turnActionExecutor.ExecuteTargetAction(chosenPiece, position, this.isSkillLocked);

		if (result != TurnActionExecutor.ActionResult.INVALID_TARGET) {
			if (result == TurnActionExecutor.ActionResult.ACTION_COMPLETED) {
				this.CompleteAction(chosenPiece, true, paralyzedPieces);
			}
			if (this.board.IsKingPendingDeath()) {
				this.ChangeState(GameState.CHOOSING_TOKEN);
			}
		}
	    
	}
	
	private void HandleSelectedPieceState(Position position, boolean isShiftDown, boolean activateSkill) {
	    BasePiece chosenPiece = this.board.GetChosenPiece();
		List<BasePiece> paralyzedPieces = chosenPiece == null
				? new ArrayList<BasePiece>()
				: GetParalyzedPieces(chosenPiece.GetColor());
		TurnActionExecutor.ActionResult result =
				turnActionExecutor.ExecuteSelectedAction(chosenPiece, position,
						activateSkill, isShiftDown);

		if (result == TurnActionExecutor.ActionResult.INVALID_TARGET) {
	    	this.board.SetChosenPiece(null);
	    	this.ChangeState(GameState.IDLE);
		} else {
			if (result == TurnActionExecutor.ActionResult.ACTION_COMPLETED) {
				this.CompleteAction(chosenPiece, false, paralyzedPieces);
			} else {
				this.isSkillLocked = activateSkill;
				this.ChangeState(GameState.CHOOSING_TARGET);
			}

			if (this.board.IsKingPendingDeath()) {
				this.ChangeState(GameState.CHOOSING_TOKEN);
			}
	    }
	}

	private void CompleteAction(BasePiece chosenPiece, boolean clearSkillLock,
			List<BasePiece> paralyzedPieces) {
		chosenPiece.OnMoveEnd(this.board);
		this.UpdateMirrors(chosenPiece);
		for (BasePiece piece : paralyzedPieces) {
			piece.RemoveBuff(BuffType.PARALYZED);
		}
		boolean actionColor = chosenPiece.GetColor();
		if (board.GetLastCapturedPiece(actionColor) != null
				&& board.GetLastCapturedPieceVersion(actionColor) == capturedPieceVersionAtTurnStart) {
			board.ClearLastCapturedPiece(actionColor);
		}
		this.ChangeTurn();
		this.board.SetChosenPiece(null);
		if (clearSkillLock) {
			this.isSkillLocked = false;
		}
		this.ChangeState(GameState.IDLE);
	}

	private List<BasePiece> GetParalyzedPieces(boolean color) {
		List<BasePiece> paralyzedPieces = new ArrayList<BasePiece>();
		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {
				BasePiece piece = board.GetPieceAtPosition(new Position(x, y));
				if (piece != null && piece.GetColor() == color
						&& piece.HasBuff(BuffType.PARALYZED)) {
					paralyzedPieces.add(piece);
				}
			}
		}
		return paralyzedPieces;
	}

	private void UpdateMirrors(BasePiece actionPiece) {
		BasePiece currentPiece = board.GetPieceAtPosition(actionPiece.GetPosition());
		board.UpdateMirrors(currentPiece != null ? currentPiece : actionPiece);
	}
	
	private void HandleIdleState(Position position) {
		BasePiece piece = this.board.GetPieceAtPosition(position);
		
		if (piece != null && piece.GetColor() == this.isWhiteTurn) {
			board.SetChosenPiece(piece);
			this.capturedPieceVersionAtTurnStart =
					board.GetLastCapturedPieceVersion(this.isWhiteTurn);
			this.ChangeState(GameState.SELECTED_PIECE);
		}
	}
	
	private void HandleBlackInitialSwap(Position position) {
		BasePiece chosenPiece = this.board.GetChosenPiece();
		BasePiece piece = this.board.GetPieceAtPosition(position);
		
		if (piece == null || piece.GetColor() == true || chosenPiece == piece) {
			board.SetChosenPiece(null);
			this.boardPanel.repaint();
			return;
		}
		
		if (chosenPiece == null) {
			board.SetChosenPiece(piece);
		}
		else {
			board.NotifySwap(chosenPiece.GetPosition(), position);
			this.board.SwapPiece(chosenPiece.GetPosition(), position);
			board.SetChosenPiece(null);
			blackAvailableSwaps--;
			
			if (blackAvailableSwaps <= 0) {
				this.ChangeState(GameState.IDLE);
				this.ChangeTurn();
			}	
		}
		
		boardPanel.repaint();
	}
	
	public void ChangeState(GameState newState) {
		if (this.currentState == GameState.GAME_OVER) return;

		this.lastState = this.currentState;
		this.currentState = newState;
		
		switch (this.currentState) {
			case INITIALIZING:
				this.SetUpGame();
				this.ChangeState(GameState.BLACK_INITIAL_SWAP);
				break;
			case BLACK_INITIAL_SWAP:
				break;
			case IDLE:
				break;
			case SELECTED_PIECE:
				break;
			case CHOOSING_TARGET:
				break;
			case GAME_OVER:
				break;
			default:
				break;
		}
		
		this.boardPanel.SetBlackInitialSwapMode(
				this.currentState == GameState.BLACK_INITIAL_SWAP);
		this.boardPanel.SetChoosingTokenMode(
				this.currentState == GameState.CHOOSING_TOKEN);
		this.boardPanel.repaint();
	}
	
	public void SetUpGame() {
		new GameInitialSetup(this.board, this.piecePool).SetUpGame();
	}
	
	@Override
	public void OnGameOver(boolean winner) {
		this.ChangeState(GameState.GAME_OVER);
		GameAudio.StopMusic();
		GameAudio.PlayGameEnd();
		this.boardPanel.ShowGameOverScreen(winner);
	}
}	