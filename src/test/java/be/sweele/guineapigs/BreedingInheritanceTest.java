package be.sweele.guineapigs;

import be.sweele.guineapigs.entity.GuineaPig;
import be.sweele.guineapigs.variant.GuineaPigVariant;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BreedingInheritanceTest {

    @BeforeAll
    static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private static Holder<GuineaPigVariant> coat(String name) {
        return Holder.direct(new GuineaPigVariant(
                new ClientAsset.ResourceTexture(
                        Identifier.fromNamespaceAndPath("guineapigs", "entity/guinea_pig/" + name)),
                Optional.empty(),
                SpawnPrioritySelectors.EMPTY));
    }

    @Test
    void babyTakesOneParentCoatWhenNoMutationIsAvailable() {
        Holder<GuineaPigVariant> ginger = coat("ginger");
        Holder<GuineaPigVariant> black = coat("black");
        RandomSource random = RandomSource.create(9876L);
        for (int i = 0; i < 500; i++) {
            Holder<GuineaPigVariant> baby =
                    GuineaPig.inheritVariant(ginger, black, () -> null, random);
            assertTrue(baby.equals(ginger) || baby.equals(black),
                    "baby coat must descend from a parent, got " + baby);
        }
    }

    @Test
    void bothParentCoatsAreReachable() {
        Holder<GuineaPigVariant> ginger = coat("ginger");
        Holder<GuineaPigVariant> black = coat("black");
        RandomSource random = RandomSource.create(4242L);
        boolean sawGinger = false, sawBlack = false;
        for (int i = 0; i < 200; i++) {
            Holder<GuineaPigVariant> baby =
                    GuineaPig.inheritVariant(ginger, black, () -> null, random);
            sawGinger |= baby.equals(ginger);
            sawBlack |= baby.equals(black);
        }
        assertTrue(sawGinger && sawBlack, "both parent coats should occur");
    }

    @Test
    void mutationFiresAboutOneTimeInTwenty() {
        Holder<GuineaPigVariant> ginger = coat("ginger");
        Holder<GuineaPigVariant> exotic = coat("himalayan");
        RandomSource random = RandomSource.create(1234L);
        int mutations = 0;
        int runs = 10_000;
        // Identical parents, so any non-parent result is unambiguously a mutation.
        for (int i = 0; i < runs; i++) {
            if (GuineaPig.inheritVariant(ginger, ginger, () -> exotic, random).equals(exotic)) {
                mutations++;
            }
        }
        assertTrue(mutations > 350 && mutations < 650,
                "expected roughly 500 mutations in " + runs + ", got " + mutations);
    }

    @Test
    void mutationFallsBackToAParentWhenNoOtherCoatExists() {
        Holder<GuineaPigVariant> only = coat("white");
        RandomSource random = RandomSource.create(7L);
        for (int i = 0; i < 200; i++) {
            assertEquals(only, GuineaPig.inheritVariant(only, only, () -> null, random));
        }
    }
}
