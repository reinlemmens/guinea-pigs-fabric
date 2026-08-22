package be.sweele.guineapigs;

import be.sweele.guineapigs.entity.GuineaPig;
import be.sweele.guineapigs.variant.GuineaPigVariant;
import be.sweele.guineapigs.variant.GuineaPigVariants;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GuineaPigsMod implements ModInitializer {
    public static final String MOD_ID = "guineapigs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<EntityType<?>> GUINEA_PIG_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, id("guinea_pig"));

    public static final EntityType<GuineaPig> GUINEA_PIG = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            GUINEA_PIG_KEY,
            EntityType.Builder.<GuineaPig>of(GuineaPig::new, MobCategory.CREATURE)
                    .sized(0.4F, 0.3F)
                    .build(GUINEA_PIG_KEY));

    public static final ResourceKey<Item> GUINEA_PIG_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, id("guinea_pig_spawn_egg"));

    public static final Item GUINEA_PIG_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            GUINEA_PIG_SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Properties()
                    .spawnEgg(GUINEA_PIG)
                    .setId(GUINEA_PIG_SPAWN_EGG_KEY)));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Synced so datapack-added coats resolve on joining clients.
        DynamicRegistries.registerSynced(
                GuineaPigVariants.REGISTRY_KEY,
                GuineaPigVariant.DIRECT_CODEC,
                GuineaPigVariant.NETWORK_CODEC);

        FabricDefaultAttributeRegistry.register(GUINEA_PIG, GuineaPig.createAttributes());

        net.minecraft.world.entity.SpawnPlacements.register(
                GUINEA_PIG,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules);

        // Meadow, Plains, Savanna, Sparse Jungle.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.PLAINS, Biomes.SPARSE_JUNGLE)
                        .or(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA)),
                MobCategory.CREATURE, GUINEA_PIG, 10, 2, 4);

        LOGGER.info("Guinea Pigs loaded");
    }
}
