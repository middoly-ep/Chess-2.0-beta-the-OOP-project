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
	
	@Override
	public boolean equals(Object obj) {
	    if (this == obj) return true;
	    if (obj == null || getClass() != obj.getClass()) return false;
	    Position position = (Position) obj;
	    return x == position.x && y == position.y;
	}

	@Override
	public int hashCode() {
	    return java.util.Objects.hash(x, y);
	}
}
