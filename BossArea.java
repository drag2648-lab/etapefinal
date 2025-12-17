package ch.epfl.cs107.icmaze.area.maps;

import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.actor.enemies.Boss;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;

/**
 * Aire du Boss - destination finale du jeu.
 * Implémente Logic pour signaler quand le Boss est vaincu.
 */
public class BossArea extends ICMazeArea implements Logic {

    private static final int SIZE = 8;
    private static final int ENTRANCE_KEY_ID = -1;  // Clé lâchée par le Boss

    private Boss boss;
    private boolean bossKeyCollected;

    public BossArea() {
        super("icmaze/Boss", "SmallArea", SIZE);
        this.bossKeyCollected = false;
    }

    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION BOSS AREA ===");

        // ===== PORTAIL OUEST (ENTRÉE) - VERROUILLÉ =====
        // Piège : on ne peut pas sortir tant que le Boss n'est pas vaincu
        addPortal(AreaPortals.W,
                "icmaze/LargeArea[3]",
                new DiscreteCoordinates(SIZE, SIZE / 2 + 1),
                ENTRANCE_KEY_ID,
                Portal.State.LOCKED);
        System.out.println("Portail Ouest créé (verrouillé avec clé du Boss)");

        // ===== BOSS AU CENTRE =====
        DiscreteCoordinates bossPos = new DiscreteCoordinates(SIZE / 2, SIZE / 2);
        boss = new Boss(this, bossPos, SIZE);
        registerActor(boss);
        System.out.println("Boss créé au centre: " + bossPos);

        System.out.println("=== BOSS AREA CRÉÉE ===\n");
    }

    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(1, getSize() / 2 + 1);
    }

    // ===== IMPLÉMENTATION DE LOGIC =====

    /**
     * Le signal est ON quand le Boss est vaincu ET la clé collectée.
     */
    @Override
    public boolean isOn() {
        return boss != null && boss.isDead() && bossKeyCollected;
    }

    @Override
    public boolean isOff() {
        return !isOn();
    }

    @Override
    public float getIntensity() {
        return isOn() ? 1.0f : 0.0f;
    }

    /**
     * Méthode appelée pour notifier que la clé du Boss a été collectée.
     */
    public void notifyKeyCollected(int keyId) {
        if (keyId == ENTRANCE_KEY_ID) {
            bossKeyCollected = true;
        }
    }

    // Accesseur pour que Key puisse notifier la collecte
    public static int getBossKeyId() {
        return ENTRANCE_KEY_ID;
    }
}