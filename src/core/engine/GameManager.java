package core.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import core.lists.GameState;
import core.lists.PieceType;
import core.pieces.BasePiece;
import core.utils.Position;

public class GameManager {
	
	private GameState currentState;
	private BoardManager board;
	
	public GameManager() {
		this.board = new BoardManager();
		this.ChangeState(GameState.INITIALIZING);
	}
	
	//GETTER & SETTER
	
	public BoardManager GetBoard() {
		return this.board;
	}
	
	public void ChangeState(GameState newState) {
		this.currentState = newState;
		
		switch (this.currentState) {
			case INITIALIZING:
				this.SetUpGame();
				break;
			case WHITE_TURN:
				break;
			case BLACK_TURN:
				break;
			case CHOOSING:
				break;
			case GAME_OVER:
				break;
			default:
				break;
		}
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
