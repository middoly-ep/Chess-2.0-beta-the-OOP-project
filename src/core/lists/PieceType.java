package core.lists;

public enum PieceType {
	PAWN(10),
	KNIGHT(7),
	BISHOP(7),
	ROOK(5),
	QUEEN(3),
	EMPOWERED_PAWN(7),
	EMPOWERED_KNIGHT(5),
	EMPOWERED_BISHOP(5),
	EMPOWERED_ROOK(3),
	EMPOWERED_QUEEN(2),
	SHIELD(7),
	LUCKY_SHIELD(3),
	KING_TOKEN(3),
	KING_ENCHANTER(3),
	SKULL(10),
	EATER(5),
	ORB_NUMBER_1(5),
	ORB_NUMBER_2(5),
	ORB_NUMBER_3(5),
	ORB_NUMBER_4(5),
	WALL(15),
	THREE_HEADED_PAWN(5),
	BLACK_HOLE(2),
	BOMB(5),
	NESTED_BOMB(2),
	NUCLEAR_BOMB(1),
	STAR(2),
	LUCKY_PIECE(1),
	CLOWN(7),
	MIRROR(1),
	DEFUSER(5),
	CANNON(5),
	DEFUSE_GUIDEBOOK(5),
	
	ORB,
	
	MUSCULAR_KING,
	PAWN_KING,
	WALL_KING,
	//METEOR_KING,
	//MEDIUM_KING,
	SUMMONER_KING,
	SHOCKWAVE_KING,
	EMPOWERER_KING,
	ARCHER_KING,
	CLOWN_KING;
	
	private int weight;
	
	public int getWeight() {
		return this.weight;
	}

	public boolean isClassicPiece() {
		return this == PAWN || this == KNIGHT || this == BISHOP || this == ROOK || this == QUEEN;
	}
	
	PieceType() {
		this.weight = 0;
	}
	
	PieceType(int weight){
		this.weight = weight;
	}
}
