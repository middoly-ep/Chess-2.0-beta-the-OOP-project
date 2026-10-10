package core.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import core.interfaces.IActivatable;
import core.interfaces.IMovable;
import core.lists.GameState;
import core.lists.PieceType;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public class GameManager {
	
	private GameState currentState;
	private BoardManager board;
	private boolean isWhiteTurn;
	private int blackAvailableSwaps;
	private BoardPanel boardPanel;
	
	public GameManager() {
		this.board = new BoardManager();
		this.boardPanel = new BoardPanel(this.board);
		this.isWhiteTurn = false;
		this.ChangeState(GameState.INITIALIZING);
		this.blackAvailableSwaps = 1;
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
	public void HandleBoardClick(Position position, boolean isShiftDown, boolean isCtrlDown) {
		BasePiece piece = this.board.GetPieceAtPosition(position);
		
		switch (this.currentState) {
			case BLACK_INITIAL_SWAP:
				this.HandleBlackInitialSwap(position);
				break;
			case IDLE:
				this.HandleIdleState(position);
				break;
			case SELECTED_PIECE:
				this.HandleSelectedPieceState(position, isShiftDown, isCtrlDown);
				break;
			case CHOOSING_TARGET:
				if (piece != null) {
					this.ChangeState(GameState.SELECTED_PIECE);
				}
				else {
					this.ChangeState(GameState.IDLE);
				}
				break;
			default:
				break;
		}
	}
	
	private void HandleSelectedPieceState(Position position, boolean isShiftDown, boolean isCtrlDown) {
	    BasePiece chosenPiece = this.board.GetChosenPiece();
	    
	    if (chosenPiece == null) {
	        this.ChangeState(GameState.IDLE);
	        return;
	    }

	    boolean actionTaken = false;

	    if (isCtrlDown) {
	        if (chosenPiece instanceof IActivatable) {
	            IActivatable activatablePiece = (IActivatable) chosenPiece;
	            if (activatablePiece.GetValidActivationSquares(this.board).contains(position)) {
	                activatablePiece.OnActivate(this.board, position);
	                actionTaken = true;
	            }
	        }
	    } 
	    else if (chosenPiece instanceof IMovable) {
	        IMovable movablePiece = (IMovable) chosenPiece;
	        MoveResult moves = movablePiece.GetReachableSquares(this.board);

	        if (moves.reachableSquares.contains(position)) {
	            this.board.MovePiece(chosenPiece.GetPosition(), position);
	            actionTaken = true;
	        } 
	        else if (moves.capturableSquares.contains(position)) {
	            // isShiftDown vẫn quản lý việc chọn chém hay bắn
	            this.board.AttackPiece(position, chosenPiece, isShiftDown); 
	            actionTaken = true;
	        }
	    }

	    this.board.SetChosenPiece(null);
	    this.ChangeState(GameState.IDLE);

	    if (actionTaken) {
	        this.ChangeTurn();
	    }
	}
	
	private void HandleIdleState(Position position) {
		BasePiece piece = this.board.GetPieceAtPosition(position);
		
		if (piece != null && piece.GetColor() == this.isWhiteTurn) {
			board.SetChosenPiece(piece);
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
		
		this.boardPanel.repaint();
	}
	
	public void SetUpGame() {
		// Square Lists
		List<Position> blackPiecesSquares = new ArrayList<>(Arrays.asList(
			new Position(0, 0),	 new Position(0, 1),	new Position(0, 2),	 new Position(0, 3),	
			new Position(0, 5),	 new Position(0, 6),	new Position(0, 7),	 new Position(1, 3),
			new Position(1, 0),	 new Position(1, 1),	new Position(1, 2),	 new Position(1, 4),	
			new Position(1, 5),	 new Position(1, 6),	new Position(1, 7)
		));
		
		List<Position> whitePiecesSquares = new ArrayList<>(Arrays.asList(
				new Position(7, 0),	 new Position(7, 1),	new Position(7, 2),	 new Position(7, 3),	
				new Position(7, 5),	 new Position(7, 6),	new Position(7, 7),	 new Position(6, 3),
				new Position(6, 0),	 new Position(6, 1),	new Position(6, 2),	 new Position(6, 4),	
				new Position(6, 5),	 new Position(6, 6),	new Position(6, 7)
		));
		
		List<Position> blackLuckySquares = new ArrayList<>(Arrays.asList(
				new Position(2, 2),	 new Position(2, 3),	new Position(2, 4),	 new Position(2, 5)	
		));
		
		List<Position> whiteLuckySquares = new ArrayList<>(Arrays.asList(
				new Position(5, 2),	 new Position(5, 3),	new Position(5, 4),	 new Position(5, 5)	
		));
		
		Position blackKingPosition = new Position(0, 4);
		Position whiteKingPosition = new Position(7, 4);
		
		SetUpPlayer(whitePiecesSquares, whiteLuckySquares, whiteKingPosition, true);
		SetUpPlayer(blackPiecesSquares, blackLuckySquares, blackKingPosition, false);
		
	}
	
	private void SetUpPlayer(List<Position> positions, List<Position> luckyPositions, Position kingPosition, boolean isWhite) {
		
		int classicCount = 0;
		
		classicCount += SetUpInitialPieces(positions, luckyPositions, isWhite);
		
		if (luckyPositions.size() > 4) classicCount += SetUpInitialPieces(luckyPositions, null, isWhite);
		
		PieceType kingType = PiecePoolManager.pool.RollKing(classicCount >= 3, isWhite);
		
		BasePiece king = Factory.MakePiece(kingType, kingPosition, isWhite);
		board.PlacePiece(kingPosition, king);
		king.OnSpawn(board);
		
	}
	
	private int SetUpInitialPieces(List<Position> positions, List<Position> luckyPositions, boolean isWhite) {
		int cnt = 0;
		for (Position pos : positions) {
			
			PieceType chosenType = PiecePoolManager.pool.RollPiece(isWhite);
			if (chosenType.isClassicPiece()) cnt++;
			if (chosenType == PieceType.LUCKY_PIECE && luckyPositions != null) {
				luckyPositions.add(pos);
			}
			else {
				this.board.PlacePiece(pos, Factory.MakePiece(chosenType, pos, isWhite));
			}
		}
		
		return cnt;
	}
	
}	