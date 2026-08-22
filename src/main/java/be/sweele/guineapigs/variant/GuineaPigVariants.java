package be.sweele.guineapigs.variant;

import be.sweele.guineapigs.GuineaPigsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;

import java.util.Optional;

/** Registry plumbing and selection helpers for guinea pig coats. */
public final class GuineaPigVariants {
    public static final ResourceKey<Registry<GuineaPigVariant>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(GuineaPigsMod.id("variant"));

    private GuineaPigVariants() {
    }

    /**
     * Pick a coat for a natural spawn. Vanilla's priority framework already
     * handles biome matching and fallback, so this delegates rather than
     * hand-rolling a weighting loop.
     */
    public static Optional<Holder.Reference<GuineaPigVariant>> selectForSpawn(SpawnContext context) {
        return VariantUtils.selectVariantToSpawn(context, REGISTRY_KEY);
    }

    /** Any coat at all, ignoring spawn conditions. Used by breeding mutations. */
    public static Optional<Holder<GuineaPigVariant>> randomAny(RegistryAccess access, RandomSource random) {
        return access.lookupOrThrow(REGISTRY_KEY).getRandom(random).map(h -> (Holder<GuineaPigVariant>) h);
    }

    /** Fallback when nothing else resolves, so the entity always has a coat. */
    public static Holder<GuineaPigVariant> any(RegistryAccess access) {
        return VariantUtils.getAny(access, REGISTRY_KEY);
    }
}
