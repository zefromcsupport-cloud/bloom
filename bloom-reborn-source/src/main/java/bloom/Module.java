package bloom;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;

public enum Module {
    PETALS("Visuals","Falling Petals"), CROSSHAIR("Visuals","Crosshair Dot"), KEYSTROKES("Visuals","Keystrokes + CPS"),
    ARMOR("Visuals","Armor Status"), COORDS("Visuals","Coordinates"), FPS("Visuals","FPS"),
    SPRINT("Comfort","Toggle Sprint"), ZOOM("Comfort","Zoom (hold C)"), NOBOB("Comfort","No View Bobbing"),
    PARTICLES("Performance","Minimal Particles"), CLOUDS("Performance","No Clouds"),
    SHADOWS("Performance","No Entity Shadows"), DISTANCE("Performance","Short Entity Distance"),
    CLOCK("Misc","Clock"), PING("Misc","Ping"), SESSION("Misc","Session Timer"),
    TEXTSHADOW("Settings","HUD Text Shadow"), HUDBG("Settings","HUD Background"), MENUPETALS("Settings","Menu Petals");

    public final String category, label;
    public boolean on;
    Module(String c, String l) { category = c; label = l; }

    public void toggle() {
        on = !on;
        GameOptions o = MinecraftClient.getInstance().options;
        switch (this) {
            case NOBOB -> o.getBobView().setValue(!on);
            case PARTICLES -> o.getParticles().setValue(on ? ParticlesMode.MINIMAL : ParticlesMode.ALL);
            case CLOUDS -> o.getCloudRenderMode().setValue(on ? CloudRenderMode.OFF : CloudRenderMode.FANCY);
            case SHADOWS -> o.getEntityShadows().setValue(!on);
            case DISTANCE -> o.getEntityDistanceScaling().setValue(on ? 0.5 : 1.0);
            case SPRINT -> { if (!on) o.sprintKey.setPressed(false); }
            default -> {}
        }
        o.write();
        save();
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("bloomreborn.properties"); }

    static void load() {
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) { p.load(in); } catch (Exception ignored) {}
        for (Module m : values())
            m.on = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m == TEXTSHADOW || m == HUDBG || m == MENUPETALS || m == FPS)));
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : values()) p.setProperty(m.name(), String.valueOf(m.on));
        try (var out = Files.newOutputStream(file())) { p.store(out, "Bloom Reborn"); } catch (Exception ignored) {}
    }
}
