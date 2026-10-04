package core;

import core.engine.BoardManager;
import core.engine.GameManager;
import core.engine.PiecePoolManager;
import core.interfaces.IMovable;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public class Main {

	public static void main(String[] args) {
		new PiecePoolManager();
		GameManager gameManager = new GameManager();
		BoardManager board = gameManager.GetBoard();

		printBoardToConsole(board);
	}
	
	public static void printPieceMoves(BoardManager board, Position pos) {
    BasePiece piece = board.GetPieceAtPosition(pos);
    
    if (piece == null) {
        System.out.println(">>> TRỐNG! Không có quân cờ nào tại (" + pos.x + ", " + pos.y + ")");
        return;
    }
    
    String color = piece.GetColor() ? "Trắng" : "Đen";
    System.out.println("\n=== TẦM HOẠT ĐỘNG CỦA " + piece.GetPieceType() + " (" + color + ") TẠI (" + pos.x + ", " + pos.y + ") ===");
    
    // Kiểm tra xem quân cờ có implement IMovable không
    if (!(piece instanceof IMovable)) {
        System.out.println(">> Quân cờ này không thể di chuyển (Không implement IMovable).");
        return;
    }
    
    // Ép kiểu để gọi hàm GetReachableSquares
    IMovable movablePiece = (IMovable) piece;
    MoveResult result = movablePiece.GetReachableSquares(board);
    
    System.out.print(">> Reachable Squares:  ");
    if (result.reachableSquares == null || result.reachableSquares.isEmpty()) {
        System.out.print("Không có.");
    } else {
        for (Position p : result.reachableSquares) {
            System.out.print("(" + p.x + ", " + p.y + ")  ");
        }
    }
    System.out.println();
    
    System.out.print(">> Capturable Squares: ");
    if (result.capturableSquares == null || result.capturableSquares.isEmpty()) {
        System.out.print("Không có mục tiêu.");
    } else {
        for (Position p : result.capturableSquares) {
            System.out.print("(" + p.x + ", " + p.y + ")  ");
        }
    }
    System.out.println("\n==================================================================");
}

	public static void printBoardToConsole(BoardManager boardManager) {
        System.out.println("================= BÀN CỜ GACHA =================");
        
        // Duyệt từ trên xuống dưới (trục Y)
        for (int x = 7; x >= 0; x--) { 
            // In số thứ tự hàng (Row) bên trái cho dễ nhìn
            System.out.print(x + " | "); 
            
            // Duyệt từ trái sang phải (trục X)
            for (int y = 0; y < 8; y++) {
                // Sử dụng hàm GetPieceAtPosition của ông
                BasePiece piece = boardManager.GetPieceAtPosition(new Position(x, y));
                
                if (piece == null) {
                    System.out.print("[      ] "); // Ô trống
                } else {
                    // Lấy tên Enum của quân cờ và cắt bớt cho vừa khung
                    String pieceName = piece.GetPieceType().name();
                    
                    // Thêm tiền tố W (Trắng) hoặc B (Đen) để phân biệt màu
                    String colorPrefix = piece.GetColor() ? "W_" : "B_";
                    
                    // In ra dạng [W_PAWN  ] hoặc [B_MUSCUL]
                    String displayText = (colorPrefix + pieceName);
                    System.out.print("[" + displayText + "] ");
                }
            }
            System.out.println(); // Xuống dòng khi hết 1 hàng
        }
        
        System.out.println("------------------------------------------------");
        System.out.println("    0          1          2          3          4          5          6          7");
    }

}
