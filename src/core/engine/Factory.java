package core.engine;

import core.enums.PieceType;
import core.kings.ArcherKing;
import core.kings.ClownKing;
import core.kings.EmpowererKing;
import core.kings.MediumKing;
import core.kings.MeteorKing;
import core.kings.MuscularKing;
import core.kings.PawnKing;
import core.kings.ShockwaveKing;
import core.kings.SummonerKing;
import core.kings.WallKing;
import core.pieces.BasePiece;
import core.pieces.Bishop;
import core.pieces.BlackHole;
import core.pieces.Bomb;
import core.pieces.Cannon;
import core.pieces.Clown;
import core.pieces.DefuseGuidebook;
import core.pieces.Defuser;
import core.pieces.Eater;
import core.pieces.EmpoweredBishop;
import core.pieces.EmpoweredKnight;
import core.pieces.EmpoweredPawn;
import core.pieces.EmpoweredQueen;
import core.pieces.EmpoweredRook;
import core.pieces.KingEnchanter;
import core.pieces.KingToken;
import core.pieces.Knight;
import core.pieces.LuckyPiece;
import core.pieces.LuckyShield;
import core.pieces.Mirror;
import core.pieces.NestedBomb;
import core.pieces.NuclearBomb;
import core.pieces.Orb;
import core.pieces.Pawn;
import core.pieces.Queen;
import core.pieces.Rook;
import core.pieces.Shield;
import core.pieces.Skull;
import core.pieces.Star;
import core.pieces.ThreeHeadedPawn;
import core.pieces.Wall;
import core.utils.Position;

public class Factory {
	
	private Factory() {
		
	}
	
	public static BasePiece MakePiece(PieceType pieceType, Position position, boolean isWhite) {
		return MakePiece(pieceType, position, isWhite, null);
	}

	public static BasePiece MakePiece(PieceType pieceType, Position position, boolean isWhite, PiecePoolManager piecePool) {
        if (pieceType == null) return null;

        switch (pieceType) {
            case PAWN: return new Pawn(position, isWhite);
            case KNIGHT: return new Knight(position, isWhite);
            case BISHOP: return new Bishop(position, isWhite);
            case ROOK: return new Rook(position, isWhite);
            case QUEEN: return new Queen(position, isWhite);
            case EMPOWERED_PAWN: return new EmpoweredPawn(position, isWhite);
            case EMPOWERED_KNIGHT: return new EmpoweredKnight(position, isWhite);
            case EMPOWERED_BISHOP: return new EmpoweredBishop(position, isWhite);
            case EMPOWERED_ROOK: return new EmpoweredRook(position, isWhite);
            case EMPOWERED_QUEEN: return new EmpoweredQueen(position, isWhite);
            case SHIELD: return new Shield(position, isWhite);
            case LUCKY_SHIELD: return new LuckyShield(position, isWhite);
            case KING_TOKEN: return new KingToken(position, isWhite);
            case KING_ENCHANTER: return new KingEnchanter(position, isWhite);
            case SKULL: return new Skull(position, isWhite);
            case EATER: return new Eater(position, isWhite);
            case ORB_NUMBER_1: return new Orb(position, isWhite, 1);
            case ORB_NUMBER_2: return new Orb(position, isWhite, 2);
            case ORB_NUMBER_3: return new Orb(position, isWhite, 3);
            case ORB_NUMBER_4: return new Orb(position, isWhite, 4);
            case WALL: return new Wall(position, isWhite);
            case THREE_HEADED_PAWN: return new ThreeHeadedPawn(position, isWhite);
            case BLACK_HOLE: return new BlackHole(position, isWhite);
            case BOMB: return new Bomb(position, isWhite);
            case NESTED_BOMB: return new NestedBomb(position, isWhite);
            case NUCLEAR_BOMB: return new NuclearBomb(position, isWhite);
            case STAR: return new Star(position, isWhite);
            case LUCKY_PIECE: return new LuckyPiece(position, isWhite);
            case CLOWN: return new Clown(position, isWhite);
            case MIRROR: return new Mirror(position, isWhite);
            case DEFUSER: return new Defuser(position, isWhite);
            case CANNON: return new Cannon(position, isWhite);
            case DEFUSE_GUIDEBOOK: return new DefuseGuidebook(position, isWhite);
            case MUSCULAR_KING: return new MuscularKing(position, isWhite);
            case PAWN_KING: return new PawnKing(position, isWhite);
            case WALL_KING: return new WallKing(position, isWhite);
            case METEOR_KING: return new MeteorKing(position, isWhite);
            case MEDIUM_KING: return new MediumKing(position, isWhite);
            case SUMMONER_KING:
                if (piecePool == null) {
                    return new SummonerKing(position, isWhite);
                }
                return new SummonerKing(position, isWhite, piecePool);
            case SHOCKWAVE_KING: return new ShockwaveKing(position, isWhite);
            case EMPOWERER_KING: return new EmpowererKing(position, isWhite);
            case ARCHER_KING: return new ArcherKing(position, isWhite);
            case CLOWN_KING: return new ClownKing(position, isWhite);
            
            default: return null;
        }
    }
}