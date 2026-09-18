package core.utils;

import java.util.ArrayList;
import java.util.List;

public class MoveResult {
	public List<Position> reachableSquares;
	public List<Position> capturableSquares;
	
	public MoveResult() {
		this.reachableSquares = new ArrayList<>();
		this.capturableSquares = new ArrayList<>();
	}
}
