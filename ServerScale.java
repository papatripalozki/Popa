package com.tinysize;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.PacketDistributor;

/** Logica del lado del servidor: aplica el tamano, ajusta atributos y sincroniza. */
public final class ServerScale {
    public static final String TAG = "tinysize_pixels";

    private static final UUID SPEED_ID = UUID.fromString("5b0e1a10-1c2d-4f55-9a11-000000000001");
    private static final UUID BLOCK_REACH_ID = UUID.fromString("5b0e1a10-1c2d-4f55-9a11-000000000002");
    private static final UUID ENTITY_REACH_ID = UUID.fromString("5b0e1a10-1c2d-4f55-9a11-000000000003");
    private static final UUID STEP_ID = UUID.fromString("5b0e1a10-1c2d-4f55-9a11-000000000004");

    private ServerScale() {}

    public static void setPixels(ServerPlayer player, int pixels) {
        player.getPersistentData().putInt(TAG, pixels);
        apply(player, ScaleManager.pixelsToScale(pixels));
    }

    public static void setNormal(ServerPlayer player) {
        player.getPersistentData().remove(TAG);
        apply(player, 1.0F);
    }

    /** Reaplica el tamano guardado (al entrar, reaparecer o cambiar de dimension). */
    public static void reapplyStored(ServerPlayer player) {
        if (player.getPersistentData().contains(TAG)) {
            apply(player, ScaleManager.pixelsToScale(player.getPersistentData().getInt(TAG)));
        } else {
            apply(player, 1.0F);
        }
    }

    public static void apply(ServerPlayer player, float scale) {
        ScaleManager.set(player.getUUID(), scale);

        double delta = scale - 1.0D;
        boolean normal = Math.abs(delta) < 0.0001D;

        setModifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID, "tinysize speed",
            normal ? 0 : delta, AttributeModifier.Operation.MULTIPLY_TOTAL);
        setModifier(player, ForgeMod.BLOCK_REACH.get(), BLOCK_REACH_ID, "tinysize block reach",
            normal ? 0 : delta, AttributeModifier.Operation.MULTIPLY_TOTAL);
        setModifier(player, ForgeMod.ENTITY_REACH.get(), ENTITY_REACH_ID, "tinysize entity reach",
            normal ? 0 : delta, AttributeModifier.Operation.MULTIPLY_TOTAL);
        // altura de escalon normal del jugador: 0.6 bloques
        setModifier(player, ForgeMod.STEP_HEIGHT_ADDITION.get(), STEP_ID, "tinysize step",
            normal ? 0 : 0.6D * delta, AttributeModifier.Operation.ADDITION);

        player.refreshDimensions();
        sync(player, scale);
    }

    public static void sync(ServerPlayer player, float scale) {
        ModNetwork.CHANNEL.send(
            PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
            new ScalePacket(player.getUUID(), scale));
    }

    private static void setModifier(ServerPlayer player, Attribute attribute, UUID id, String name,
                                    double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (amount != 0) {
            instance.addTransientModifier(new AttributeModifier(id, name, amount, operation));
        }
    }
}
