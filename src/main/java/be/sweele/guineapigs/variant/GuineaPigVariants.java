package be.sweele.guineapigs.variant;

import be.sweele.guineapigs.GuineaPigsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.variant.PriorityProvider;
import net.minecraft.world.entity.variant.SpawnContext;

import java.util.Optional;

/** Registry plumbing and selection helpers for guinea pig coats. */
public final class GuineaPigVariants {
    public static final ResourceKey<Registry<GuineaPigVariant>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(GuineaPigsMod.id("variant"));

    private GuineaPigVariants() {
    }

    /**
     * Pick a coat for a natural spawn. The priority framework already handles
     * biome matching and fallback, so this is a delegation, not a weighting loop.
     */
    public static Optional<Holder.Reference<GuineaPigVariant>> selectForSpawn(
            RegistryAccess access, SpawnContext context, RandomSource random) {
        return access.lookupOrThrow(REGISTRY_KEY)
                .listElements()
                .collect(java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toList(),
                        list -> PriorityProvider.pick(list.stream(), Holder::value, random, context)));
    }

    /** Any coat at all, ignoring spawn conditions. Used by breeding mutations. */
    public static Optional<Holder.Reference<GuineaPigVariant>> randomAny(
            RegistryAccess access, RandomSource random) {
        return access.lookupOrThrow(REGISTRY_KEY).getRandom(random);
    }
}
