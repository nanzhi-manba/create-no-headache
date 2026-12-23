package com.nanzhi.createnoheadache;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(CreateNoHeadache.MOD_ID)
public class CreateNoHeadache {
    public static final String MOD_ID = "create_no_headache";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateNoHeadache(FMLJavaModLoadingContext context) {
        LOGGER.info("Create: No Headache initialized");
    }
}
