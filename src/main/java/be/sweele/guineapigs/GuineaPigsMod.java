package be.sweele.guineapigs;

import be.sweele.guineapigs.entity.GuineaPig;
import be.sweele.guineapigs.item.GuineaPigInHandItem;
import be.sweele.guineapigs.variant.GuineaPigVariant;
import be.sweele.guineapigs.variant.GuineaPigVariants;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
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
                    // Matches the model: 10px deep, 8px tall including legs.
                    // A smaller box than the visible animal makes it fiddly to click.
                    .sized(0.6F, 0.5F)
                    .build(GUINEA_PIG_KEY));

    public static final ResourceKey<Item> GUINEA_PIG_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, id("guinea_pig_spawn_egg"));

    public static final Item GUINEA_PIG_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            GUINEA_PIG_SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Properties()
                    .spawnEgg(GUINEA_PIG)
                    .setId(GUINEA_PIG_SPAWN_EGG_KEY)));

    public static final ResourceKey<Item> RAW_GUINEA_PIG_KEY =
            ResourceKey.create(Registries.ITEM, id("raw_guinea_pig"));

    public static final Item RAW_GUINEA_PIG = Registry.register(
            BuiltInRegistries.ITEM,
            RAW_GUINEA_PIG_KEY,
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())
                    .setId(RAW_GUINEA_PIG_KEY)));

    public static final ResourceKey<Item> COOKED_GUINEA_PIG_KEY =
            ResourceKey.create(Registries.ITEM, id("cooked_guinea_pig"));

    public static final Item COOKED_GUINEA_PIG = Registry.register(
            BuiltInRegistries.ITEM,
            COOKED_GUINEA_PIG_KEY,
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build())
                    .setId(COOKED_GUINEA_PIG_KEY)));

    /**
     * The coat of a carried guinea pig, as a plain id. The whole animal lives
     * in the vanilla entity_data component, but that one is not sent to
     * clients, and the shoulder layer needs to know which texture to draw.
     */
    public static final DataComponentType<Identifier> COAT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            id("coat"),
            DataComponentType.<Identifier>builder()
                    .persistent(Identifier.CODEC)
                    .networkSynchronized(Identifier.STREAM_CODEC)
                    .build());

    public static final ResourceKey<Item> GUINEA_PIG_IN_HAND_KEY =
            ResourceKey.create(Registries.ITEM, id("guinea_pig_in_hand"));

    public static final Item GUINEA_PIG_IN_HAND = Registry.register(
            BuiltInRegistries.ITEM,
            GUINEA_PIG_IN_HAND_KEY,
            new GuineaPigInHandItem(new Item.Properties()
                    .stacksTo(1)
                    .setId(GUINEA_PIG_IN_HAND_KEY)));

    /** Vanilla's tab keys are private, so address them by id. */
    private static ResourceKey<CreativeModeTab> vanillaTab(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(name));
    }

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

        CreativeModeTabEvents.modifyOutputEvent(vanillaTab("spawn_eggs"))
                .register(out -> {
                    out.accept(GUINEA_PIG_SPAWN_EGG.getDefaultInstance());
                    out.accept(GUINEA_PIG_IN_HAND.getDefaultInstance());
                });
        CreativeModeTabEvents.modifyOutputEvent(vanillaTab("food_and_drinks"))
                .register(out -> {
                    out.accept(RAW_GUINEA_PIG.getDefaultInstance());
                    out.accept(COOKED_GUINEA_PIG.getDefaultInstance());
                });

        net.minecraft.world.entity.SpawnPlacements.register(
                GUINEA_PIG,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules);

        // Meadow, Plains, Savanna, Sparse Jungle.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.PLAINS, Biomes.SPARSE_JUNGLE)
                        .or(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA)),
                MobCategory.CREATURE, GUINEA_PIG, 12, 3, 6);

        LOGGER.info("Guinea Pigs loaded");
    }
}
