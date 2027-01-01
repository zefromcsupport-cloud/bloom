package bloom;
import java.util.*;
import net.minecraft.client.gui.DrawContext;

/** Rasterises a shape once into horizontal strips so drawing it each frame is cheap. */
final class Shapes {
    interface Test { boolean in(double x, double y); }

    static List<int[]> raster(int r, Test t) {
        List<int[]> out = new ArrayList<>();
        for (int y = -r; y <= r; y++)
            for (int x = -r, start = Integer.MIN_VALUE; x <= r + 1; x++) {
                boolean in = x <= r && t.in(x, y);
                if (in && start == Integer.MIN_VALUE) start = x;
                if (!in && start != Integer.MIN_VALUE) { out.add(new int[]{start, y, x - start}); start = Integer.MIN_VALUE; }
            }
        return out;
    }

    static void draw(DrawContext c, List<int[]> spans, int ox, int oy, int color) {
        for (int[] s : spans) c.fill(ox + s[0], oy + s[1], ox + s[0] + s[2], oy + s[1] + 1, color);
    }

    /** Signed distance to petal i (negative = inside). R is the outer radius. */
    static double petal(int i, double x, double y, double R) {
        double mid = Math.toRadians(-126 + i * 72), half = Math.toRadians(36), r = Math.hypot(x, y);
        double gap = R * .045, k = R * .11;
        double a = mid - half, b = mid + half;
        double[] d = { r - R, R * .39 - r,
            x * Math.sin(a) - y * Math.cos(a) + gap, -x * Math.sin(b) + y * Math.cos(b) + gap };
        double max = -1e9, sum = 0;
        for (double v : d) { max = Math.max(max, v); double u = Math.max(v + k, 0); sum += u * u; }
        return Math.min(max + k, 0) + Math.sqrt(sum) - k;
    }

    /** Icons in a -1..1 box: flower, gear, bolt, feather, dashed ring. */
    static boolean icon(int i, double x, double y) {
        double r = Math.hypot(x, y), a = Math.atan2(y, x);
        switch (i) {
            case 0: {
                double fy = y + .35, fr = Math.hypot(x, fy);
                boolean bloom = fr > .18 && fr < .42 + .16 * Math.cos(6 * Math.atan2(fy, x));
                boolean leaves = y > .25 && Math.hypot(Math.abs(x) - .45, y - .35) < .48 && Math.hypot(Math.abs(x) - .45, y - .25) < .55;
                return bloom || leaves;
            }
            case 1: return r > .32 && r < (Math.cos(6 * a) > .3 ? 1 : .74);
            case 2: return y < 0 ? x > -.7 - y * .1 && x < .15 && y > -1 && x > -y - .75 && y > -x - .85 || x >= .15 && x < .75 && y > -.15 && x < .75 + y
                : x < .7 && x > -.15 && y < 1 && x < .75 - y || x <= -.15 && x > -.7 && y < .15 && x > y - .75;
            case 3: {
                double u = (x - y) / 1.414, v = (x + y) / 1.414;
                double e = Math.hypot((u - .25) / .95, v / .55);
                return e < 1 && e > .72 || Math.abs(v) < .1 && u > -1.25 && u < .35;
            }
            default: return r < .95 && r > .7 && Math.abs(x) > .12 | y < 0 && !(x > 0 && Math.abs(y) < .16);
        }
    }
}
