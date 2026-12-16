package com.tinysize;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Solo se carga en el cliente. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void apply(UUID id, float scale) {
        ScaleManager.set(id, scale);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Player player = mc.level.getPlayerByUUID(id);
            if (player != null) {
                player.refreshDimensions();
            }
        }
    }
}
