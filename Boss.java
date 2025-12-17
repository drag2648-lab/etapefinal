package ch.epfl.cs107.icmaze.actor.enemies;

import ch.epfl.cs107.icmaze.RandomGenerator;
import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.collectable.Key;
import ch.epfl.cs107.icmaze.actor.projectiles.WaterProjectile;
import ch.epfl.cs107.icmaze.actor.util.Cooldown;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.List;

/**
 * Boss final du jeu ICMaze.
 */
public class Boss extends Enemy {

    private static final int MAX_HEALTH_POINTS = 5;
    private static final int ANIMATION_DURATION = 60;
    private static final int BOSS_KEY_ID = -1;
    private static final float BARRAGE_COOLDOWN = 2.0f;

    private final OrientedAnimation animation;
    private final Cooldown barrageCooldown;
    private final int areaSize;

    private boolean hasBeenHit;
    private final List<DiscreteCoordinates> teleportPositions;

    public Boss(Area area, DiscreteCoordinates position, int areaSize) {
        super(area, Orientation.DOWN, position);
        this.areaSize = areaSize;
        this.hasBeenHit = false;
        this.barrageCooldown = new Cooldown(BARRAGE_COOLDOWN);

        // Créer animation
        Vector anchor = new Vector(-0.5f, 0f);
        Orientation[] orders = {Orientation.DOWN, Orientation.RIGHT, Orientation.UP, Orientation.LEFT};

        animation = new OrientedAnimation(
                "icmaze/boss",
                ANIMATION_DURATION / 3,
                this,
                anchor,
                orders,
                4, 2, 2, 32, 32,
                true
        );

        // Positions de téléportation (milieu de chaque bord)
        teleportPositions = new ArrayList<>();
        teleportPositions.add(new DiscreteCoordinates(areaSize / 2, 1));        // Sud
        teleportPositions.add(new DiscreteCoordinates(areaSize / 2, areaSize - 2)); // Nord
        teleportPositions.add(new DiscreteCoordinates(1, areaSize / 2));        // Ouest
        teleportPositions.add(new DiscreteCoordinates(areaSize - 2, areaSize / 2)); // Est
    }

    @Override
    public int getMaxHealthPoints() {
        return MAX_HEALTH_POINTS;
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        if (isDead() || isDying()) {
            return;
        }

        if (!hasBeenHit) {
            // Immobile tant que pas attaqué
            animation.update(deltaTime);
            return;
        }

        // Une fois activé, tirer des projectiles
        if (!animation.isCompleted()) {
            animation.update(deltaTime);
        } else {
            if (barrageCooldown.ready(deltaTime)) {
                fireProjectileBarrage();
            }
            animation.reset();
        }
    }

    public void onHit(int damage) {
        if (!hasBeenHit) {
            // Premier coup : se téléporter et s'activer
            hasBeenHit = true;
            teleportToRandomPosition();
            animation.reset();
        } else {
            // Coups suivants : se téléporter et perdre HP
            teleportToRandomPosition();
            takeDamage(damage);

            // Si mort, lâcher la clé
            if (isDead()) {
                dropKey();
            }
        }
    }

    private void teleportToRandomPosition() {
        DiscreteCoordinates currentPos = getCurrentMainCellCoordinates();
        List<DiscreteCoordinates> availablePositions = new ArrayList<>();

        for (DiscreteCoordinates pos : teleportPositions) {
            if (!pos.equals(currentPos)) {
                availablePositions.add(pos);
            }
        }

        if (!availablePositions.isEmpty()) {
            DiscreteCoordinates newPos = availablePositions.get(
                    RandomGenerator.rng.nextInt(availablePositions.size())
            );
            setCurrentPosition(newPos.toVector());
            orientate(Orientation.DOWN);
        }
    }

    private void fireProjectileBarrage() {
        DiscreteCoordinates pos = getCurrentMainCellCoordinates();
        Orientation facing = getOrientation();

        // Choisir une case aléatoire à laisser libre (le "gap")
        int gapIndex;

        if (facing == Orientation.UP || facing == Orientation.DOWN) {
            // Barrage horizontal
            gapIndex = RandomGenerator.rng.nextInt(areaSize);

            for (int x = 0; x < areaSize; x++) {
                if (x == gapIndex) continue;

                DiscreteCoordinates projectilePos;
                if (facing == Orientation.UP) {
                    projectilePos = new DiscreteCoordinates(x, pos.y + 1);
                } else {
                    projectilePos = new DiscreteCoordinates(x, pos.y - 1);
                }

                WaterProjectile projectile = new WaterProjectile(
                        getOwnerArea(), facing, projectilePos
                );
                getOwnerArea().registerActor(projectile);
            }
        } else {
            // Barrage vertical
            gapIndex = RandomGenerator.rng.nextInt(areaSize);

            for (int y = 0; y < areaSize; y++) {
                if (y == gapIndex) continue;

                DiscreteCoordinates projectilePos;
                if (facing == Orientation.RIGHT) {
                    projectilePos = new DiscreteCoordinates(pos.x + 1, y);
                } else {
                    projectilePos = new DiscreteCoordinates(pos.x - 1, y);
                }

                WaterProjectile projectile = new WaterProjectile(
                        getOwnerArea(), facing, projectilePos
                );
                getOwnerArea().registerActor(projectile);
            }
        }
    }

    private void dropKey() {
        Key key = new Key(
                getOwnerArea(),
                Orientation.DOWN,
                getCurrentMainCellCoordinates(),
                BOSS_KEY_ID
        );
        getOwnerArea().registerActor(key);
    }

    @Override
    protected void drawEnemy(Canvas canvas) {
        animation.draw(canvas);
    }

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(new BossInteractionHandler(), isCellInteraction);
    }

    private class BossInteractionHandler implements ICMazeInteractionVisitor {
        @Override
        public void interactWith(ICMazePlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                player.takeDamage(1);
            }
        }
    }
}