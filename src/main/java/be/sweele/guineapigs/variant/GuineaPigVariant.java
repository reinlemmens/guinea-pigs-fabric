package be.sweele.guineapigs.variant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.entity.variant.PriorityProvider;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;

import java.util.List;
import java.util.Optional;

/**
 * One guinea pig coat. Mirrors vanilla's CatVariant: a record in a dynamic
 * registry, carrying its own spawn conditions via the priority framework.
 */
public record GuineaPigVariant(
        ClientAsset.ResourceTexture adultAssetInfo,
        Optional<ClientAsset.ResourceTexture> babyAssetInfo,
        SpawnPrioritySelectors spawnConditions
) implements PriorityProvider<SpawnContext, SpawnCondition> {

    public static final Codec<GuineaPigVariant> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ClientAsset.ResourceTexture.DEFAULT_FIELD_CODEC.forGetter(GuineaPigVariant::adultAssetInfo),
            ClientAsset.ResourceTexture.CODEC.optionalFieldOf("baby_asset_id").forGetter(GuineaPigVariant::babyAssetInfo),
            SpawnPrioritySelectors.CODEC.optionalFieldOf("spawn_conditions", SpawnPrioritySelectors.EMPTY)
                    .forGetter(GuineaPigVariant::spawnConditions)
    ).apply(instance, GuineaPigVariant::new));

    public static final Codec<GuineaPigVariant> NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ClientAsset.ResourceTexture.DEFAULT_FIELD_CODEC.forGetter(GuineaPigVariant::adultAssetInfo),
            ClientAsset.ResourceTexture.CODEC.optionalFieldOf("baby_asset_id").forGetter(GuineaPigVariant::babyAssetInfo)
    ).apply(instance, (adult, baby) -> new GuineaPigVariant(adult, baby, SpawnPrioritySelectors.EMPTY)));

    public static final Codec<Holder<GuineaPigVariant>> CODEC =
            RegistryFileCodec.create(GuineaPigVariants.REGISTRY_KEY, DIRECT_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<GuineaPigVariant>> STREAM_CODEC =
            ByteBufCodecs.holderRegistry(GuineaPigVariants.REGISTRY_KEY);

    @Override
    public List<Selector<SpawnContext, SpawnCondition>> selectors() {
        return this.spawnConditions.selectors();
    }

    /** Adult texture, or the baby texture when one is defined and the entity is a baby. */
    public ClientAsset.ResourceTexture assetInfo(boolean baby) {
        return baby ? this.babyAssetInfo.orElse(this.adultAssetInfo) : this.adultAssetInfo;
    }
}
