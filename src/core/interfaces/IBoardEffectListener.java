package core.interfaces;

import core.utils.Position;

public interface IBoardEffectListener {
	void OnShot(Position origin, Position target);
	void OnExplosion(Position center, int radius);
	void OnSummon(Position position);
	default void OnSlash(Position origin, int forwardDirection) {
	}
}
