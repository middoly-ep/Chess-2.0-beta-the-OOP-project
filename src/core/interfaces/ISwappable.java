package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.utils.Position;

public interface ISwappable {
	
	default void Swap(Position position, BoardManager board) {
		BasePiece self = (BasePiece)this;
		board.PlacePiece(self.GetPosition(), board.GetPieceAtPosition(position));
		board.PlacePiece(position, self);
	}
}
