package core.interfaces;

import java.util.List;

import core.engine.BoardManager;
import core.utils.Position;

public interface IActivatable {
	public List<Position> GetValidActivationSquares(BoardManager board);
	public boolean OnActivate(BoardManager board, Position position);
	public int GetActivationLeft();
}
