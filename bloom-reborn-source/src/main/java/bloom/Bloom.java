package bloom;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class Bloom implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey;
    private static final long START = System.currentTimeMillis();
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private boolean wasDown;
    private int line;

    @Override public void onInitializeClient() {
        Module.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Open Bloom Menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Bloom Reborn"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Bloom Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Bloom Reborn"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) mc.setScreen(new RadialScreen());
            if (Module.SPRINT.on && mc.player != null && mc.currentScreen == null) mc.options.sprintKey.setPressed(true);
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx));
    }

    private void text(DrawContext c, String s) {
        var font = MinecraftClient.getInstance().textRenderer;
        if (Module.HUDBG.on) c.fill(3, line - 2, 8 + font.getWidth(s), line + 10, 0x80402038);
        c.drawText(font, s, 5, line, 0xFFFFE8F4, Module.TEXTSHADOW.on);
        line += 13;
    }

    private void key(DrawContext c, String s, boolean down, int x, int y, int w) {
        c.fill(x, y, x + w, y + 18, down ? 0xC0F0A8D0 : 0x80402038);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    private void hud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (Module.PETALS.on) RadialScreen.petals(c, w, h);
        line = 5;
        if (Module.FPS.on) text(c, mc.getCurrentFps() + " FPS");
        if (Module.COORDS.on) text(c, String.format("XYZ %d %d %d  %s", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), mc.player.getHorizontalFacing().asString()));
        if (Module.PING.on && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) text(c, e.getLatency() + " ms");
        }
        if (Module.CLOCK.on) text(c, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Module.SESSION.on) {
            long s = (System.currentTimeMillis() - START) / 1000;
            text(c, String.format("Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
        }
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !wasDown && mc.currentScreen == null) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        if (Module.KEYSTROKES.on) {
            var o = mc.options;
            int y = line + 2;
            key(c, "W", o.forwardKey.isPressed(), 25, y, 18);
            key(c, "A", o.leftKey.isPressed(), 5, y + 20, 18);
            key(c, "S", o.backKey.isPressed(), 25, y + 20, 18);
            key(c, "D", o.rightKey.isPressed(), 45, y + 20, 18);
            key(c, clicks.size() + " CPS", down, 5, y + 40, 58);
        }
        if (Module.ARMOR.on) {
            int y = h - 90;
            for (ItemStack s : mc.player.getArmorItems()) {
                if (!s.isEmpty()) { c.drawItem(s, w - 22, y + 54); c.drawItemInSlot(mc.textRenderer, s, w - 22, y + 54); }
                y -= 18;
            }
        }
        if (Module.CROSSHAIR.on) c.fill(w / 2 - 1, h / 2 - 1, w / 2 + 1, h / 2 + 1, 0xFFFF80C0);
    }
}
