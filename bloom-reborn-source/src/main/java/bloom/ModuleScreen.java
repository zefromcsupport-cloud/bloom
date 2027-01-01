package bloom;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ModuleScreen extends Screen {
    private final String category;
    public ModuleScreen(String category) { super(Text.literal(category)); this.category = category; }

    @Override protected void init() {
        int y = 45;
        for (Module m : Module.values()) {
            if (!m.category.equals(category)) continue;
            addDrawableChild(ButtonWidget.builder(label(m), b -> { m.toggle(); b.setMessage(label(m)); })
                .dimensions(width / 2 - 100, y, 200, 20).build());
            y += 23;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(new RadialScreen()))
            .dimensions(width / 2 - 50, y + 8, 100, 20).build());
    }

    private Text label(Module m) { return Text.literal(m.label + ": " + (m.on ? "§dON" : "§7OFF")); }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFF6B4D6);
    }

    @Override public boolean shouldPause() { return false; }
}
