package dev.nxy.client;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main-Entrypoint. Die eigentliche Arbeit passiert im ClientInitializer. */
public class NxyMod implements ModInitializer {
    public static final String NAME = "NXY CLIENT";
    public static final Logger LOG = LoggerFactory.getLogger("nxy-client");

    @Override
    public void onInitialize() {
        LOG.info("{} geladen", NAME);
    }
}
