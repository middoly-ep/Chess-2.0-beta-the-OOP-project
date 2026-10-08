package core.utils;

public class Position {
	public int x;
	public int y;
	
	public Position(int x, int y) {
		this.x = x;
		this.y = y;
	}
	
	public static Position MouseToBoardPosition(int mouseX, int mouseY, int tileSize) {
	    int y = mouseX / tileSize;
	    int x = mouseY / tileSize;
	    
	    return new Position(x, y);
	}
}
