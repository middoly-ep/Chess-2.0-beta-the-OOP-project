package core.engine;

import java.util.List;

import core.pieces.BasePiece;
import core.utils.Position;

public final class BoardManager {
	public List<List<BasePiece>> board;
	

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	public BasePiece GetPieceAtPosition(Position position) {
		return board.get(position.x).get(position.y);
	}
	
	public boolean isValidSquare(Position position) {
		return position.x >= 0 && position.x < 8 && position.y >= 0 && position.y < 8;
	}

}
