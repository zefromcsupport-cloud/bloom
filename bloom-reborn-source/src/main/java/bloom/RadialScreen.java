package bloom;
import java.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class RadialScreen extends Screen {
    private static final String[] NAMES = {"Visuals", "Settings", "Performance", "Comfort", "Misc"};
    private static int cached;
    @SuppressWarnings("unchecked")
    private static final List<int[]>[][] SPANS = new List[5][4]; // fill, edge, glow, icon
    private static List<int[]> hub, hubEdge;

    public RadialScreen() { super(Text.literal("Bloom Reborn")); }

    static void petals(DrawContext c, int w, int h) {
        double t = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 28; i++) {
            int x = (int) Math.floorMod((long) (i * 137 + t * (8 + i % 5) + Math.sin(t + i) * 12), (long) w);
            int y = (int) Math.floorMod((long) (i * 71 + t * (14 + i % 7 * 3)), (long) h);
            c.fill(x, y + 1, x + 4, y + 3, 0xC0F6B4D6);
            c.fill(x + 1, y, x + 3, y + 4, 0xC0F6B4D6);
        }
    }

    private static void build(int R) {
        if (cached == R) return;
        cached = R;
        double edge = Math.max(2, R * .013);
        for (int i = 0; i < 5; i++) {
            final int p = i;
            SPANS[i][0] = Shapes.raster(R, (x, y) -> Shapes.petal(p, x, y, R) <= -edge);
            SPANS[i][1] = Shapes.raster(R, (x, y) -> { double d = Shapes.petal(p, x, y, R); return d > -edge && d <= 0; });
            SPANS[i][2] = Shapes.raster(R + R / 20, (x, y) -> { double d = Shapes.petal(p, x, y, R); return d > 0 && d < R * .035; });
            int s = Math.max(8, R / 12);
            SPANS[i][3] = Shapes.raster(s, (x, y) -> Shapes.icon(p, x / s, y / s));
        }
        int hr = (int) (R * .21);
        hub = Shapes.raster(hr, (x, y) -> Math.hypot(x, y) < hr - edge);
        hubEdge = Shapes.raster(hr, (x, y) -> { double d = Math.hypot(x, y); return d >= hr - edge && d <= hr; });
    }

    private int radius() {
        var win = client.getWindow();
        return (int) (Math.min(win.getFramebufferWidth(), win.getFramebufferHeight()) * .43);
    }

    private int hovered(double mx, double my) {
        double s = client.getWindow().getScaleFactor();
        for (int i = 0; i < 5; i++)
            if (Shapes.petal(i, (mx - width / 2.0) * s, (my - height / 2.0) * s, radius()) <= 0) return i;
        return -1;
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta); // blurred background
        if (Module.MENUPETALS.on) petals(c, width, height);
        int R = radius(), over = hovered(mx, my);
        build(R);
        float s = (float) client.getWindow().getScaleFactor();
        int cx = (int) (width * s / 2), cy = (int) (height * s / 2);
        c.getMatrices().push();
        c.getMatrices().scale(1 / s, 1 / s, 1);
        for (int i = 0; i < 5; i++) {
            Shapes.draw(c, SPANS[i][2], cx, cy, i == over ? 0x70FFD0E8 : 0x28FFD0E8);
            Shapes.draw(c, SPANS[i][0], cx, cy, i == over ? 0xC0A04C7C : 0x90603454);
            Shapes.draw(c, SPANS[i][1], cx, cy, 0xFFF0B8D8);
            Shapes.draw(c, SPANS[i][3], ix(i, cx, R), iy(i, cy, R) - R / 20, 0xFFFFF0F8);
        }
        Shapes.draw(c, hub, cx, cy, 0xD0804870);
        Shapes.draw(c, hubEdge, cx, cy, 0xFFF0B8D8);
        c.getMatrices().pop();
        for (int i = 0; i < 5; i++)
            c.drawCenteredTextWithShadow(textRenderer, NAMES[i], (int) (ix(i, cx, R) / s), (int) ((iy(i, cy, R) + R * .09) / s), 0xFFFFFFFF);
        int head = (int) (R * .21 / s);
        if (client.player != null) {
            PlayerSkinDrawer.draw(c, client.player.getSkinTextures(), width / 2 - head / 2, height / 2 - head / 2, head);
            c.drawCenteredTextWithShadow(textRenderer, client.player.getName(), width / 2, height / 2 + (int) (R * .23 / s), 0xFFFFFFFF);
        }
    }

    private static int ix(int i, int cx, int R) { return cx + (int) (Math.cos(Math.toRadians(-126 + i * 72)) * R * .69); }
    private static int iy(int i, int cy, int R) { return cy + (int) (Math.sin(Math.toRadians(-126 + i * 72)) * R * .69); }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int i = hovered(mx, my);
        if (button == 0 && i >= 0) { client.setScreen(new ModuleScreen(NAMES[i])); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean shouldPause() { return false; }
}
