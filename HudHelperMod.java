package com.example.hudhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class HudHelperMod implements ClientModInitializer {
    public static final HudConfig CONFIG = new HudConfig();

    private static KeyBinding toggleHud;
    private static KeyBinding addWaypoint;
    private static KeyBinding clearWaypoints;

    @Override
    public void onInitializeClient() {
        CONFIG.load();

        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hudhelper.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.hudhelper"));
        addWaypoint = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hudhelper.add_waypoint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.hudhelper"));
        clearWaypoints = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hudhelper.clear_waypoints", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.hudhelper"));

        HudRenderCallback.EVENT.register(HudRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(HudHelperMod::onTick);
    }

    private static void onTick(MinecraftClient client) {
        while (toggleHud.wasPressed()) {
            CONFIG.hudVisible = !CONFIG.hudVisible;
            CONFIG.save();
        }
        while (addWaypoint.wasPressed()) {
            WaypointManager.addAtPlayer(client);
        }
        while (clearWaypoints.wasPressed()) {
            WaypointManager.clear();
        }
        HudRenderer.tick(client);
        ReminderManager.tick(client);
        ChunkSaver.tick(client);
    }
}
