package com.mrmjiq.blood;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BloodMod implements ModInitializer {

    public static final String MOD_ID = "blood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Players who were sneaking on the previous tick, to detect the moment Shift is pressed. */
    private static final Set<UUID> WAS_SNEAKING = new HashSet<>();

    @Override
    public void onInitialize() {
        ModItems.init();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                boolean sneaking = player.isShiftKeyDown();
                boolean justPressed = sneaking && !WAS_SNEAKING.contains(player.getUUID());

                if (sneaking) {
                    WAS_SNEAKING.add(player.getUUID());
                } else {
                    WAS_SNEAKING.remove(player.getUUID());
                }

                if (!justPressed || player.isSpectator()) {
                    continue;
                }

                ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
                if (!held.is(ModItems.BLOOD_BLADE)) {
                    continue;
                }
                if (player.getCooldowns().isOnCooldown(held)) {
                    continue;
                }

                SonicBoom.fire(player, held);
                player.getCooldowns().addCooldown(held, SonicBoom.COOLDOWN_TICKS);
            }
        });

        LOGGER.info("Blood Mod loaded - sneak with the Blood Blade to fire a Sonic Boom.");
    }
}
