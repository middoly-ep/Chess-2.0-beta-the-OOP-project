package core.interfaces;

import core.utils.Position;

public interface IBoardEffectListener {
	void OnShot(Position origin, Position target);
	void OnExplosion(Position center, int radius);
	default void OnExplosion(Position center, int radius, double visualScale) {
		OnExplosion(center, radius);
	}
	void OnSummon(Position position);
	default void OnSlash(Position origin, int forwardDirection) {
	}
	default void OnSacrifice(Position position) {
	}
	default void OnNuke(Position center, int radius) {
	}
	default void OnShockwave(int forwardDirection) {
	}
	default void OnSwap(Position firstPosition, Position secondPosition) {
	}
	default void OnBlackHole(Position center) {
	}
}
