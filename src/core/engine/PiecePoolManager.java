package core.engine;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import core.lists.PieceType;

public class PiecePoolManager {
	
	public static PiecePoolManager pool;
	
	private Map<PieceType, Integer> whitePool = new EnumMap<>(PieceType.class);
	private Map<PieceType, Integer> blackPool = new EnumMap<>(PieceType.class);
	private int whitePiecesLeft;
	private int blackPiecesLeft;
	private Random randomizer = new Random();
	
	public PiecePoolManager() {
		int totalWeight = 0;
		for (PieceType pieceType : PieceType.values()) {
			int w = pieceType.getWeight();
			
			if (w > 0) {
				whitePool.put(pieceType, w);
				blackPool.put(pieceType, w);
				totalWeight += w;
			}
		}
		
		this.blackPiecesLeft = totalWeight;
		this.whitePiecesLeft = totalWeight;
		pool = this;
	}
	
	public void RemovePieceType(PieceType pieceType, boolean isWhite) {
		if (isWhite) {
			whitePiecesLeft -= whitePool.get(pieceType);
			whitePool.put(pieceType, 0);
		}
		else {
			blackPiecesLeft -= blackPool.get(pieceType);
			blackPool.put(pieceType, 0);
		}
	}
	
	public PieceType RollPiece(boolean isWhite) {
		int piecesLeft = isWhite ? whitePiecesLeft : blackPiecesLeft;
		if (piecesLeft <= 0) return null;
		
		Map<PieceType, Integer> pool = isWhite ? whitePool : blackPool;
		
		int randomValue = randomizer.nextInt(piecesLeft);
		
		for (Map.Entry<PieceType, Integer> entry : pool.entrySet()) {
			int w = entry.getValue();
			randomValue -= w;
			
			if (randomValue <= 0) {
				PieceType type = entry.getKey();
				pool.put(type, w - 1);
				if (isWhite) whitePiecesLeft--; else blackPiecesLeft--;
				return type;
			}
		}
		
		return null;
	}
}
