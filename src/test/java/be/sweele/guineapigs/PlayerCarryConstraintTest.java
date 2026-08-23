package be.sweele.guineapigs;

import net.minecraft.world.entity.EntityTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Documents why a guinea pig cannot ride a player. */
class PlayerCarryConstraintTest {

    @BeforeAll
    static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test
    void playersAreNotSerializableSoNothingCanRideThem() {
        // Entity.startRiding returns false on the server when the vehicle's
        // type is not serializable. EntityTypes.PLAYER is built with noSave().
        assertFalse(EntityTypes.PLAYER.canSerialize(),
                "if this ever becomes true, riding a player may be possible");
    }

    @Test
    void armourStandsAreSerializable() {
        // Which is why the earlier riding test passed and was misleading.
        assertTrue(EntityTypes.ARMOR_STAND.canSerialize());
    }
}
