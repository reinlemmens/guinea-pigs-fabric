package be.sweele.guineapigs.entity;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

/**
 * Keeps guinea pigs together. Real ones are herd animals and are miserable
 * alone, so a lone pig walks back to the nearest of its own kind.
 *
 * <p>Deliberately not {@code FollowMobGoal}: that one follows any nearby mob,
 * which would have them trailing after cows.
 */
public class StayWithHerdGoal extends Goal {
    private final GuineaPig pig;
    private final double speed;
    /** Start walking back when the nearest herd mate is further than this. */
    private final double rejoinDistance;
    /** Stop once this close, so they settle rather than pile up. */
    private final double comfortDistance;
    private final double searchRadius;

    private GuineaPig mate;
    private int recheckCooldown;

    public StayWithHerdGoal(GuineaPig pig, double speed, double rejoinDistance,
                            double comfortDistance, double searchRadius) {
        this.pig = pig;
        this.speed = speed;
        this.rejoinDistance = rejoinDistance;
        this.comfortDistance = comfortDistance;
        this.searchRadius = searchRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // A sitting pet stays put, and a tamed pig prefers its owner.
        if (this.pig.isOrderedToSit() || this.pig.isInSittingPose()) {
            return false;
        }
        if (this.recheckCooldown > 0) {
            this.recheckCooldown--;
            return false;
        }
        this.recheckCooldown = 20 + this.pig.getRandom().nextInt(40);

        List<GuineaPig> nearby = this.pig.level().getEntitiesOfClass(
                GuineaPig.class,
                this.pig.getBoundingBox().inflate(this.searchRadius),
                other -> other != this.pig && other.isAlive());

        GuineaPig closest = null;
        double best = Double.MAX_VALUE;
        for (GuineaPig other : nearby) {
            double d = this.pig.distanceToSqr(other);
            if (d < best) {
                best = d;
                closest = other;
            }
        }

        if (closest == null || best < this.rejoinDistance * this.rejoinDistance) {
            return false;
        }
        this.mate = closest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mate != null
                && this.mate.isAlive()
                && !this.pig.isOrderedToSit()
                && this.pig.distanceToSqr(this.mate) > this.comfortDistance * this.comfortDistance;
    }

    @Override
    public void start() {
        this.pig.getNavigation().moveTo(this.mate, this.speed);
    }

    @Override
    public void stop() {
        this.mate = null;
        this.pig.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.mate != null) {
            this.pig.getLookControl().setLookAt(this.mate, 10.0F, this.pig.getMaxHeadXRot());
            // Re-path periodically; the mate moves too.
            if (this.pig.tickCount % 10 == 0) {
                this.pig.getNavigation().moveTo(this.mate, this.speed);
            }
        }
    }
}
