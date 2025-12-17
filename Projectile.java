package ch.epfl.cs107.icmaze.actor.projectiles;

import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite représentant un projectile dans le jeu ICMaze.
 */
public abstract class Projectile extends MovableAreaEntity implements Interactor, Interactable {

    private static final float SPEED = 1.0f;
    private static final int MAX_DISTANCE = 7;

    private int remainingDistance;
    private boolean isStopped;

    public Projectile(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);
        this.remainingDistance = MAX_DISTANCE;
        this.isStopped = false;
    }

    public abstract int getDamage();

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        if (isStopped) {
            getOwnerArea().unregisterActor(this);
            return;
        }

        if (!isDisplacementOccurs()) {
            remainingDistance--;

            if (remainingDistance <= 0) {
                getOwnerArea().unregisterActor(this);
                return;
            }

            move((int) (8 / SPEED));
        }
    }

    public void stop() {
        isStopped = true;
    }

    public boolean isFinished() {
        return remainingDistance <= 0 || isStopped;
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return false;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }

    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    @Override
    public boolean wantsCellInteraction() {
        return !isFinished();
    }

    @Override
    public boolean wantsViewInteraction() {
        return false;
    }

    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return getCurrentCells();
    }

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(new ProjectileInteractionHandler(), isCellInteraction);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICMazeInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    private class ProjectileInteractionHandler implements ICMazeInteractionVisitor {
        @Override
        public void interactWith(ch.epfl.cs107.icmaze.actor.ICMazePlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                player.takeDamage(getDamage());
                stop();
            }
        }
    }
}