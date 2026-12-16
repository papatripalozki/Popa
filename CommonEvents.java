package com.tinysize;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = TinySizeMod.MOD_ID)
public class CommonEvents {

    // ---------------- Comandos ----------------

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("size")
                // sin requires(): cualquier jugador lo puede usar, sin trucos
                .then(Commands.literal("normal")
                    .executes(ctx -> setNormal(ctx.getSource())))
                .then(Commands.argument("pixels", IntegerArgumentType.integer(1, 64))
                    .executes(ctx -> setPixels(ctx.getSource(),
                        IntegerArgumentType.getInteger(ctx, "pixels"))))
        );
    }

    private static int setPixels(CommandSourceStack source, int pixels) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerScale.setPixels(player, pixels);
        source.sendSuccess(() -> Component.literal("Ahora mides " + pixels + " pixeles de alto."), false);
        return 1;
    }

    private static int setNormal(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerScale.setNormal(player);
        source.sendSuccess(() -> Component.literal("Tamano normal restaurado."), false);
        return 1;
    }

    // ---------------- Hitbox y altura de los ojos ----------------

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (event.getEntity() instanceof Player player) {
            float scale = ScaleManager.get(player.getUUID());
            if (scale != 1.0F) {
                event.setNewSize(event.getNewSize().scale(scale));
                event.setNewEyeHeight(event.getNewEyeHeight() * scale);
            }
        }
    }

    // ---------------- Salto y caida proporcionales ----------------

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player) {
            float scale = ScaleManager.get(player.getUUID());
            if (scale != 1.0F) {
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, motion.y * scale, motion.z);
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            float scale = ScaleManager.get(player.getUUID());
            if (scale < 1.0F) {
                event.setDistance(event.getDistance() * scale);
            }
        }
    }

    // ---------------- Conservar y sincronizar el tamano ----------------

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().contains(ServerScale.TAG)) {
            event.getEntity().getPersistentData().putInt(ServerScale.TAG,
                event.getOriginal().getPersistentData().getInt(ServerScale.TAG));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerScale.reapplyStored(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerScale.reapplyStored(player);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerScale.reapplyStored(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ScaleManager.remove(event.getEntity().getUUID());
    }

    /** Cuando alguien empieza a ver a otro jugador, le mandamos el tamano de ese jugador. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> viewer),
                new ScalePacket(target.getUUID(), ScaleManager.get(target.getUUID())));
        }
    }
}
