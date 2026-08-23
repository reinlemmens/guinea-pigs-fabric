package be.sweele.guineapigs.item;

import be.sweele.guineapigs.GuineaPigsMod;
import be.sweele.guineapigs.entity.GuineaPig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;

/**
 * A guinea pig you are carrying. Holds the whole animal — coat, name, age,
 * health and who tamed it — so setting it down returns the same individual
 * rather than a fresh one.
 *
 * <p>Riding the player would have kept the animal visible, but Minecraft
 * refuses it: {@code Entity.startRiding} rejects any vehicle whose type is not
 * serializable, and players are not. See PlayerCarryConstraintTest.
 */
public class GuineaPigInHandItem extends Item {

    public GuineaPigInHandItem(Properties properties) {
        super(properties);
    }

    /** Packs a live guinea pig into a stack, preserving everything about it. */
    public static ItemStack of(GuineaPig pig) {
        ItemStack stack = new ItemStack(GuineaPigsMod.GUINEA_PIG_IN_HAND);
        try (ProblemReporter.ScopedCollector problems =
                     new ProblemReporter.ScopedCollector(pig.problemPath(), GuineaPigsMod.LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(problems, pig.registryAccess());
            pig.saveWithoutId(output);
            CompoundTag tag = output.buildResult();
            stack.set(DataComponents.ENTITY_DATA,
                    TypedEntityData.of(GuineaPigsMod.GUINEA_PIG, tag));
        }
        pig.getVariant().unwrapKey().ifPresent(key ->
                stack.set(GuineaPigsMod.COAT, key.identifier()));
        if (pig.hasCustomName()) {
            stack.set(DataComponents.CUSTOM_NAME, pig.getCustomName());
        }
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        BlockPos placeAt = context.getClickedPos().relative(context.getClickedFace());
        ItemStack stack = context.getItemInHand();

        GuineaPig pig = GuineaPigsMod.GUINEA_PIG.create(serverLevel, EntitySpawnReason.BUCKET);
        if (pig == null) {
            return InteractionResult.FAIL;
        }
        pig.snapTo(placeAt.getX() + 0.5D, placeAt.getY(), placeAt.getZ() + 0.5D,
                context.getHorizontalDirection().getOpposite().toYRot(), 0.0F);

        TypedEntityData<?> stored = stack.get(DataComponents.ENTITY_DATA);
        if (stored != null) {
            stored.loadInto(pig);
            // loadInto restores the saved position too; put it back where clicked.
            pig.snapTo(placeAt.getX() + 0.5D, placeAt.getY(), placeAt.getZ() + 0.5D,
                    context.getHorizontalDirection().getOpposite().toYRot(), 0.0F);
        }

        serverLevel.addFreshEntity(pig);
        level.playSound(null, placeAt, SoundEvents.RABBIT_AMBIENT, SoundSource.NEUTRAL, 0.6F, 1.4F);

        Player player = context.getPlayer();
        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
