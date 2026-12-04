package paintcraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Клиентское хранилище цветов: ключ -> 6 цветов ARGB (порядок сторон как у Direction.getId()). */
public final class PaintData {
    private static final Map<String, int[]> MAP = new ConcurrentHashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("paintcraft.json");
    private static volatile boolean hasMobs = false;

    private PaintData() {}

    public static int[] get(String key) { return MAP.get(key); }
    public static boolean hasMobs() { return hasMobs; }

    public static void set(String key, int[] v) { MAP.put(key, v.clone()); update(); save(); }
    public static void remove(String key) { MAP.remove(key); update(); save(); }

    private static void update() { hasMobs = MAP.keySet().stream().anyMatch(k -> k.startsWith("mob:")); }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            try (Reader r = Files.newBufferedReader(FILE)) {
                Map<String, int[]> m = GSON.fromJson(r, new TypeToken<Map<String, int[]>>() {}.getType());
                if (m != null) MAP.putAll(m);
            }
            update();
        } catch (Exception ignored) {}
    }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(MAP, w);
        } catch (Exception ignored) {}
    }
}
