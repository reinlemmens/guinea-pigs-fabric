package be.sweele.guineapigs;

import be.sweele.guineapigs.variant.GuineaPigVariant;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class VariantCodecTest {

    @BeforeAll
    static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private static GuineaPigVariant solid(String name) {
        return new GuineaPigVariant(
                new ClientAsset.ResourceTexture(
                        Identifier.fromNamespaceAndPath("guineapigs", "entity/guinea_pig/" + name)),
                Optional.empty(),
                SpawnPrioritySelectors.EMPTY);
    }

    @Test
    void directCodecRoundTripsAVariantWithNoSpawnConditions() {
        GuineaPigVariant variant = solid("ginger");
        JsonElement json = GuineaPigVariant.DIRECT_CODEC
                .encodeStart(JsonOps.INSTANCE, variant)
                .getOrThrow();
        GuineaPigVariant decoded = GuineaPigVariant.DIRECT_CODEC
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow();
        assertEquals(variant, decoded);
    }

    @Test
    void directCodecUsesTheAssetIdKey() {
        JsonElement json = GuineaPigVariant.DIRECT_CODEC
                .encodeStart(JsonOps.INSTANCE, solid("ginger"))
                .getOrThrow();
        assertTrue(json.getAsJsonObject().has("asset_id"),
                "expected asset_id key, got: " + json);
        assertEquals("guineapigs:entity/guinea_pig/ginger",
                json.getAsJsonObject().get("asset_id").getAsString());
    }

    @Test
    void babyTextureFallsBackToAdultWhenAbsent() {
        GuineaPigVariant variant = solid("ginger");
        assertEquals(variant.assetInfo(false), variant.assetInfo(true));
    }

    @Test
    void babyTextureIsUsedWhenPresent() {
        GuineaPigVariant variant = new GuineaPigVariant(
                new ClientAsset.ResourceTexture(Identifier.parse("guineapigs:entity/guinea_pig/ginger")),
                Optional.of(new ClientAsset.ResourceTexture(Identifier.parse("guineapigs:entity/guinea_pig/ginger_baby"))),
                SpawnPrioritySelectors.EMPTY);
        assertNotEquals(variant.assetInfo(false), variant.assetInfo(true));
    }
}
