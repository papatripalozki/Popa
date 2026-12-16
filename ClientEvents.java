package com.tinysize;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Escala el modelo del jugador al dibujarlo (solo cliente). */
@Mod.EventBusSubscriber(modid = TinySizeMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onRenderPre(RenderPlayerEvent.Pre event) {
        float scale = ScaleManager.get(event.getEntity().getUUID());
        if (scale != 1.0F) {
            PoseStack stack = event.getPoseStack();
            stack.pushPose();
            stack.scale(scale, scale, scale);
        }
    }

    @SubscribeEvent
    public static void onRenderPost(RenderPlayerEvent.Post event) {
        float scale = ScaleManager.get(event.getEntity().getUUID());
        if (scale != 1.0F) {
            event.getPoseStack().popPose();
        }
    }
}
