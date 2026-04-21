package com.visualtoggle2.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class VisualToggleMod implements ClientModInitializer {

    public static final String MOD_ID = "visualtoggle2";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static KeyBinding visualKey;
    public static KeyBinding effectsKey;
    public static KeyBinding gammaKey;

    // Visual starts TRUE = normal weather/time shown
    // When false = suppress weather, force noon
    public static boolean visualActive = true;
    public static boolean effectsActive = false;
    public static boolean gammaActive = false;

    // Saved effects
    private static double savedDamageTilt = 0.0;
    private static boolean savedViewBobbing = true;
    private static double savedFovEffectScale = 1.0;
    private static double savedDarknessEffectScale = 1.0;
    // Gamma
    private static double savedGamma = 1.0;
    private static final long FORCED_NOON_TIME = 6000L;
    private static double lastAppliedGamma = Double.NaN;

    public static boolean appleSkinLoaded = false;

    // HUD
    private static String hudMessage = "";
    private static int hudTimer = 0;
    private static final int HUD_TICKS_VISIBLE = 40;
    private static final int HUD_TICKS_FADE = 20;

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "keys"));

    @Override
    public void onInitializeClient() {
        LOGGER.info("Visual Toggle Mod 2 initialized!");
        appleSkinLoaded = FabricLoader.getInstance().isModLoaded("appleskin");

        visualKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualtoggle2.visual", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY));
        effectsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualtoggle2.effects", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
        gammaKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualtoggle2.gamma", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void setAppleSkinVisible(boolean visible) {
        if (!appleSkinLoaded) return;
        try {
            Path jsonPath = FabricLoader.getInstance().getConfigDir().resolve("appleskin.json");
            if (Files.exists(jsonPath)) {
                String content = Files.readString(jsonPath);
                if (visible) {
                    content = content
                        .replace("\"showSaturationHudOverlay\":false", "\"showSaturationHudOverlay\":true")
                        .replace("\"showSaturationHudOverlay\": false", "\"showSaturationHudOverlay\": true")
                        .replace("\"showFoodValuesHudOverlay\":false", "\"showFoodValuesHudOverlay\":true")
                        .replace("\"showFoodValuesHudOverlay\": false", "\"showFoodValuesHudOverlay\": true")
                        .replace("\"showFoodExhaustionHudUnderlay\":false", "\"showFoodExhaustionHudUnderlay\":true")
                        .replace("\"showFoodExhaustionHudUnderlay\": false", "\"showFoodExhaustionHudUnderlay\": true");
                } else {
                    content = content
                        .replace("\"showSaturationHudOverlay\":true", "\"showSaturationHudOverlay\":false")
                        .replace("\"showSaturationHudOverlay\": true", "\"showSaturationHudOverlay\": false")
                        .replace("\"showFoodValuesHudOverlay\":true", "\"showFoodValuesHudOverlay\":false")
                        .replace("\"showFoodValuesHudOverlay\": true", "\"showFoodValuesHudOverlay\": false")
                        .replace("\"showFoodExhaustionHudUnderlay\":true", "\"showFoodExhaustionHudUnderlay\":false")
                        .replace("\"showFoodExhaustionHudUnderlay\": true", "\"showFoodExhaustionHudUnderlay\": false");
                }
                Files.writeString(jsonPath, content);
            }
        } catch (Exception e) {
            LOGGER.warn("AppleSkin config toggle failed: {}", e.getMessage());
        }
        boolean runtimeUpdated = setAppleSkinRuntimeVisible(visible);
        if (!runtimeUpdated) {
            LOGGER.debug("AppleSkin runtime config not updated (class layout may differ).");
        }
    }

    private boolean setAppleSkinRuntimeVisible(boolean visible) {
        String[] configCandidates = new String[] {
                "squeek.appleskin.ModConfig",
                "squeek.appleskin.client.ModConfig",
                "squeek.appleskin.client.Config",
                "squeek.appleskin.client.config.ModConfig",
                "squeek.appleskin.client.ModConfig"
        };
        String[] fields = new String[] {
                "showSaturationHudOverlay",
                "showFoodValuesHudOverlay",
                "showFoodExhaustionHudUnderlay"
        };

        for (String className : configCandidates) {
            try {
                Class<?> clazz = Class.forName(className);
                Object configTarget = getAppleSkinConfigInstance(clazz);
                if (configTarget == null) continue;

                boolean changed = false;
                for (String fieldName : fields) {
                    Field field = getFieldIfPresent(clazz, fieldName);
                    if (field == null) continue;
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (type == boolean.class || type == Boolean.class) {
                        field.set(configTarget, visible);
                        changed = true;
                    }
                }

                if (changed) {
                    invokeNoArgIfPresent(clazz, null, "init");
                    invokeNoArgIfPresent(clazz, configTarget, "save");
                    invokeNoArgIfPresent(clazz, configTarget, "write");
                    invokeNoArgIfPresent(clazz, configTarget, "sync");
                    return true;
                }
            } catch (Throwable ignored) {
                // Optional integration: class or field names can differ between AppleSkin versions.
            }
        }
        return false;
    }

    private Object getAppleSkinConfigInstance(Class<?> clazz) {
        String[] staticFieldCandidates = new String[] {"INSTANCE", "instance", "CONFIG", "config"};
        for (String fieldName : staticFieldCandidates) {
            Field field = getFieldIfPresent(clazz, fieldName);
            if (field == null) continue;
            try {
                field.setAccessible(true);
                return field.get(null);
            } catch (Throwable ignored) {
                // Continue with next strategy.
            }
        }
        try {
            Method getter = clazz.getDeclaredMethod("getInstance");
            getter.setAccessible(true);
            return getter.invoke(null);
        } catch (Throwable ignored) {
            // Last fallback below.
        }
        invokeNoArgIfPresent(clazz, null, "init");
        for (String fieldName : staticFieldCandidates) {
            Field field = getFieldIfPresent(clazz, fieldName);
            if (field == null) continue;
            try {
                field.setAccessible(true);
                return field.get(null);
            } catch (Throwable ignored) {
                // Continue with next strategy.
            }
        }
        return null;
    }

    private Field getFieldIfPresent(Class<?> clazz, String name) {
        try {
            return clazz.getDeclaredField(name);
        } catch (NoSuchFieldException ignored) {
            return null;
        }
    }

    private void invokeNoArgIfPresent(Class<?> clazz, Object target, String methodName) {
        try {
            Method method = clazz.getDeclaredMethod(methodName);
            method.setAccessible(true);
            method.invoke(target);
        } catch (Throwable ignored) {
            // Method is optional across versions.
        }
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.options == null) return;

        // H - Visual toggle
        if (visualKey.wasPressed()) {
            visualActive = !visualActive;
            refreshVisualRenderer(client);
            // Visual ON = normal, Visual OFF = clear+noon
            showHudMessage(visualActive ? "Visual: ON" : "Visual: OFF");
        }

        // B - Effects toggle
        if (effectsKey.wasPressed()) {
            effectsActive = !effectsActive;
            if (effectsActive) {
                savedDamageTilt = client.options.getDamageTiltStrength().getValue();
                savedViewBobbing = client.options.getBobView().getValue();
                savedFovEffectScale = client.options.getFovEffectScale().getValue();
                client.options.getDamageTiltStrength().setValue(0.0);
                client.options.getBobView().setValue(false);
                client.options.getFovEffectScale().setValue(0.0);
                client.options.getParticles().setValue(ParticlesMode.ALL);
                setAppleSkinVisible(false);
                client.options.write();
                showHudMessage("Effects: ON");
            } else {
                client.options.getDamageTiltStrength().setValue(savedDamageTilt);
                client.options.getBobView().setValue(savedViewBobbing);
                client.options.getFovEffectScale().setValue(savedFovEffectScale);
                client.options.getParticles().setValue(ParticlesMode.MINIMAL);
                setAppleSkinVisible(true);
                client.options.write();
                showHudMessage("Effects: OFF");
            }
        }

        // Z - Fullbright
        if (gammaKey.wasPressed()) {
            gammaActive = !gammaActive;
            if (gammaActive) {
                savedGamma = client.options.getGamma().getValue();
                savedDarknessEffectScale = client.options.getDarknessEffectScale().getValue();
                client.options.getGamma().setValue(1000.0);
                client.options.getDarknessEffectScale().setValue(0.0);
                lastAppliedGamma = 1000.0;
                invalidateLightmap(client);
                showHudMessage("Fullbright: ON");
            } else {
                client.options.getGamma().setValue(savedGamma);
                client.options.getDarknessEffectScale().setValue(savedDarknessEffectScale);
                invalidateLightmap(client);
                client.options.write();
                showHudMessage("Fullbright: OFF");
            }
        }

        // Force gamma every tick to resist external overrides.
        if (gammaActive) {
            client.options.getGamma().setValue(1000.0);
            client.options.getDarknessEffectScale().setValue(0.0);
            if (Double.isNaN(lastAppliedGamma) || Math.abs(lastAppliedGamma - 1000.0) > 0.001) {
                invalidateLightmap(client);
                lastAppliedGamma = 1000.0;
            }
        }

        // Force particles globally every tick (ON=ALL, OFF=MINIMAL).
        client.options.getParticles().setValue(effectsActive ? ParticlesMode.ALL : ParticlesMode.MINIMAL);
        if (effectsActive) {
            client.options.getDamageTiltStrength().setValue(0.0);
            client.options.getBobView().setValue(false);
            client.options.getFovEffectScale().setValue(0.0);
        }

        if (hudTimer > 0) hudTimer--;
    }

    private void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (hudTimer <= 0 || hudMessage.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) return;

        float alpha = hudTimer > HUD_TICKS_FADE ? 1.0f : (float) hudTimer / HUD_TICKS_FADE;
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        int textWidth = client.textRenderer.getWidth(hudMessage);
        int x = (screenWidth - textWidth) / 2;
        int y = screenHeight - 50;

        context.fill(x - 3, y - 2, x + textWidth + 3, y + 10, ((int)(alpha * 100) << 24));
        context.drawText(client.textRenderer, hudMessage, x, y, ((int)(alpha * 255) << 24) | 0xFFFFFF, true);
    }

    public static void showHudMessage(String message) {
        hudMessage = message;
        hudTimer = HUD_TICKS_VISIBLE + HUD_TICKS_FADE;
    }

    // Visual ON = show normal weather/time, Visual OFF = suppress
    public static boolean isVisualActive() { return visualActive; }
    public static boolean isGammaActive() { return gammaActive; }

    public static long getForcedNoonTime() {
        return FORCED_NOON_TIME;
    }

    private void invalidateLightmap(MinecraftClient client) {
        if (client == null || client.gameRenderer == null) return;

        if (invokeBadOptimizationsLightmapHook()) {
            return;
        }

        try {
            Object lightmap = client.gameRenderer.getLightmapTextureManager();
            if (lightmap == null) return;

            Field dirty = getFieldIfPresent(lightmap.getClass(), "dirty");
            if (dirty != null) {
                dirty.setAccessible(true);
                dirty.setBoolean(lightmap, true);
            }

            tryInvokeLightmapUpdate(lightmap);
        } catch (Throwable ignored) {
            // Keep gameplay stable if internals are changed by other mods.
        }
    }

    private void tryInvokeLightmapUpdate(Object lightmap) {
        try {
            Method m = lightmap.getClass().getDeclaredMethod("update", float.class);
            m.setAccessible(true);
            m.invoke(lightmap, 1.0f);
            return;
        } catch (Throwable ignored) {
            // Continue fallback methods below.
        }
        try {
            Method m = lightmap.getClass().getDeclaredMethod("tick");
            m.setAccessible(true);
            m.invoke(lightmap);
        } catch (Throwable ignored) {
            // Method naming differs by mappings/version.
        }
    }

    private boolean invokeBadOptimizationsLightmapHook() {
        String[] hookClasses = new String[] {
                "net.badoptimizations.client.hooks.LightmapHooks",
                "net.badoptimizations.client.hooks.BOHooks",
                "me.someaddon.badoptimizations.client.hooks.LightmapHooks",
                "me.someaddon.badoptimizations.client.hooks.BOHooks"
        };
        String[] methods = new String[] {
                "invalidateLightmapCache",
                "invalidateCache",
                "markLightmapDirty"
        };

        for (String className : hookClasses) {
            try {
                Class<?> hookClass = Class.forName(className);
                for (String methodName : methods) {
                    try {
                        Method method = hookClass.getDeclaredMethod(methodName);
                        method.setAccessible(true);
                        method.invoke(null);
                        return true;
                    } catch (NoSuchMethodException ignored) {
                        // Try next method candidate.
                    }
                }
            } catch (Throwable ignored) {
                // Optional dependency not present or renamed.
            }
        }
        return false;
    }

    private void refreshVisualRenderer(MinecraftClient client) {
        if (client == null || client.worldRenderer == null) return;
        try {
            client.worldRenderer.scheduleTerrainUpdate();
            client.worldRenderer.reload();
        } catch (Throwable ignored) {
            // Renderer internals may be altered by other optimization mods.
        }
    }
}
