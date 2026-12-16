package com.tinysize;

import net.minecraftforge.fml.common.Mod;

@Mod(TinySizeMod.MOD_ID)
public class TinySizeMod {
    public static final String MOD_ID = "tinysize";

    public TinySizeMod() {
        ModNetwork.register();
    }
}
