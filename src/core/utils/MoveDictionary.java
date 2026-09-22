package core.utils;

public class MoveDictionary {
	public static final Position[] EIGHT_DIRECTIONS = {
			new Position(-1, -1),	new Position(-1, 0),	new Position(-1, 1),
			new Position(0, -1),							new Position(0, 1),		
			new Position(1, -1),	new Position(1, 0),		new Position(1, 1)
	};
	
	public static final Position[] ROOK_DIRECTIONS = {
			new Position(1, 0), new Position(0, 1), 
		    new Position(-1, 0), new Position(0, -1)
	};
	
	public static final Position[] BISHOP_DIRECTIONS = {
			new Position(-1, -1),	new Position(-1, 1),
			new Position(1, -1),	new Position(1, 1)
	};
	
	public static final Position[] KNIGHT_SQUARES = {
								new Position(2, -1),	new Position(2, 1),	
				new Position(1, -2),									new Position(1, 2),
				new Position(-1, -2),									new Position(-1, 2),	
								new Position(-2, -1),	new Position(-2, 1)
	};
	
	public static final Position[] STAR_SQUARES = {
		new Position(2, -2),	new Position(2, -1),	new Position(2, 0),		new Position(2, 1),		new Position(2, 2),
		new Position(1, -2),	new Position(1, -1),	new Position(1, 0),		new Position(1, 1),		new Position(1, 2),
		new Position(0, -2),	new Position(0, -1),							new Position(0, 1),		new Position(0, 2),
		new Position(-1, -2),	new Position(-1, -1),	new Position(-1, 0),	new Position(-1, 1),	new Position(-1, 2),
		new Position(-2, -2),	new Position(-2, -1),	new Position(-2, 0),	new Position(-2, 1),	new Position(-2, 2)
	};
	
	public static final Position[] LEFT_RIGHT = {
		new Position(0, -1),
		new Position(0, 1)
	};
}
