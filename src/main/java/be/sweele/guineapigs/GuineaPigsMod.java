package be.sweele.guineapigs;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GuineaPigsMod implements ModInitializer {
    public static final String MOD_ID = "guineapigs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Guinea Pigs loaded");
    }
}
