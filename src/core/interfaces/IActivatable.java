package core.interfaces;

import core.engine.BoardManager;
import core.utils.Position;

public interface IActivatable {
	public void OnActivate(BoardManager board, Position position);
}
