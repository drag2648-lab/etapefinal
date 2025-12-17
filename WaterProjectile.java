package ch.epfl.cs107.icmaze.actor.projectiles;

import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

/**
 * Projectile d'eau lancé par le Boss.
 */
public class WaterProjectile extends Projectile {

    private static final int ANIMATION_DURATION = 12;
    private static final int DAMAGE = 1;

    private final Animation animation;

    public WaterProjectile(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);

        animation = new Animation(
                ANIMATION_DURATION / 4,
                Sprite.extractSprites(
                        "icmaze/waterProjectile",
                        4,
                        1f, 1f,
                        this,
                        32, 32
                ),
                true
        );
    }

    @Override
    public int getDamage() {
        return DAMAGE;
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        animation.update(deltaTime);
    }

    @Override
    public void draw(Canvas canvas) {
        animation.draw(canvas);
    }
}