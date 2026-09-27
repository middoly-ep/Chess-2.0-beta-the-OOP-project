package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;

public interface IFusable {
	
	public void OnFusion(BasePiece consumer, BoardManager board);
}
