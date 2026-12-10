package com.va2xs.phone;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entrypoint. Note: there is NO item and NO recipe, the phone is opened by keybind only. */
public class Va2xsPhone implements ModInitializer {
    public static final String MOD_ID = "va2xsphone";
    public static final Logger LOGGER = LoggerFactory.getLogger("va2xs phone");

    @Override
    public void onInitialize() {
        LOGGER.info("va2xs phone loaded");
    }
}
