package wild.visuals;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public record Opt(String tab, String key, String name, float def, float min, float max, String[] choices) {
        public boolean toggle() { return choices == null && max == 0; }
        public boolean slider() { return choices == null && max != 0; }
    }
    public static final String[] TABS = {"Walka", "HUD", "Wygląd", "Szafka", "Kill efekty", "Zwierzaki"};
    public static final List<Opt> OPTS = new ArrayList<>();
    private static final Map<String, Float> VALUES = new HashMap<>();

    public static final String[] EFFECTS = {"Wył.", "UFO", "Pogrzeb", "Piorun", "Dusza", "Czarna dziura", "Anioł", "Rakieta", "Kowadło", "Meteor"};
    public static final int[] SKY = {0, 0x7B4DFF, 0xFF7AC8, 0xFF8A4C, 0x5CE1C2, 0x8B0F1A, 0x0B0F3A};
    public static final int[] FOG = {0, 0xC3A6FF, 0xFFC4E4, 0xFFC08A, 0xC8FFF0, 0x3A0509, 0x2B1B6B};
    public static final long[] TIME = {-1, 6000, 12800, 18000};
    public static final int[] COLOR = {0xFFFFFF, 0x3DBBFF, 0xFF66C4, 0xFFC83D, 0x55FF88, 0};
    public static final String[] FONTS = {"default", "uniform", "alt", "illageralt", "ui"};
    public static final String[] CAPE_FILES = {"", "blue", "purple", "fire"};
    public static final int[] ACCENT = {0xFF8B6CFF, 0xFF3DBBFF, 0xFFFF5C9D, 0xFF4DE38A, 0xFFFFB83D};
    private static final String[] COLORS = {"Fiolet", "Błękit", "Róż", "Zieleń", "Złoto"};

    private static void on(String tab, String key, String name, boolean def) { OPTS.add(new Opt(tab, key, name, def ? 1 : 0, 0, 0, null)); }
    private static void pick(String tab, String key, String name, int def, String... c) { OPTS.add(new Opt(tab, key, name, def, 0, 0, c)); }
    private static void range(String tab, String key, String name, float def, float min, float max) { OPTS.add(new Opt(tab, key, name, def, min, max, null)); }

    static {
        String w = "Walka", h = "HUD", l = "Wygląd", s = "Szafka", k = "Kill efekty", p = "Zwierzaki";
        pick(w, "hitSound", "Hit sound", 1, "Brak", "Bąbel", "Bonk", "Neon", "Cios");
        pick(w, "critSound", "Crit sound", 1, "Brak", "Szkło", "Mocny", "Moneta");
        range(w, "volume", "Głośność dźwięków", 1f, 0f, 1f);
        pick(w, "particle", "Cząsteczki po ciosie", 1, "Brak", "Gwiazdki", "Serca", "Śnieżynki", "Blask", "Kryształki");
        pick(w, "particleColor", "Kolor cząsteczek", 0, COLORS);
        range(w, "amount", "Ilość cząsteczek", 12, 4, 40);
        on(w, "bubbles", "Hit Bubbles", true);
        on(w, "esp", "Target ESP", true);
        on(w, "target", "Target HUD", true);
        on(w, "targetHead", "Target HUD: głowa", true);
        on(w, "targetArmor", "Target HUD: zbroja", true);
        OPTS.add(new Opt("-", "targetX", "", 0.54f, 0, 1, null));
        OPTS.add(new Opt("-", "targetY", "", 0.56f, 0, 1, null));
        range(w, "targetScale", "Target HUD: rozmiar", 1f, 0.6f, 2f);
        on(w, "mortal", "Manekin do zabicia", true);
        on(h, "watermark", "Watermark", true);
        on(h, "fps", "FPS", true);
        on(h, "ping", "Ping", true);
        on(h, "xyz", "Koordynaty", true);
        on(h, "cps", "CPS", false);
        on(h, "dir", "Kierunek", false);
        on(h, "clock", "Zegar", false);
        on(h, "kills", "Licznik zabójstw", true);
        on(h, "keys", "Klawisze", true);
        on(h, "armor", "Armor HUD", true);
        on(h, "potions", "Potion HUD", true);
        on(h, "inventory", "Inventory HUD", false);
        on(h, "notify", "Powiadomienia", true);
        pick(h, "crosshair", "Celownik", 0, "Vanilla", "Kropka", "Krzyżyk", "Kółko");
        pick(l, "accent", "Kolor interfejsu", 0, COLORS);
        pick(l, "sky", "Niebo", 0, "Vanilla", "Fiolet", "Róż", "Zachód", "Mięta", "Krew", "Noc neon");
        pick(l, "time", "Pora dnia", 0, "Serwer", "Dzień", "Zachód", "Noc");
        on(l, "jump", "Jump Circles", true);
        on(l, "hat", "China Hat", false);
        on(l, "trail", "Smuga za graczem", false);
        on(l, "zoom", "Zoom (C)", true);
        on(l, "sprint", "Auto sprint", false);
        pick(s, "knife", "Nóż (pusta ręka)", 1, "Wył.", "Talon szafirowy", "Talon rubinowy", "Karambit kryształowy", "Motylek zorza");
        on(s, "arm", "Pokaż rękę z nożem", true);
        range(s, "vmX", "Nóż: lewo / prawo", 0, -0.5f, 0.5f);
        range(s, "vmY", "Nóż: dół / góra", 0, -0.5f, 0.5f);
        range(s, "vmZ", "Nóż: bliżej / dalej", 0, -0.5f, 0.5f);
        range(s, "vmRot", "Nóż: obrót", 0, -90, 90);
        pick(s, "cape", "Peleryna", 1, "Z konta", "Niebieska", "Fioletowa", "Ogień", "Brak");
        pick(s, "nickColor", "Kolor nicku", 0, "Domyślny", "Błękit", "Róż", "Złoty", "Zielony", "Tęcza");
        pick(s, "nickFont", "Czcionka nicku", 0, "Zwykła", "Uniform", "Zaklęcia", "Illager", "Wild");
        pick(k, "kill", "Efekt zabójstwa", 1, EFFECTS);
        on(k, "killSound", "Dźwięk zabójstwa", true);
        pick(p, "pet", "Zwierzak", 0, "Brak", "Kosmita", "Pies", "Kot", "Duszek", "Smoczek");
        range(p, "petSize", "Rozmiar", 1f, 0.5f, 2f);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("wildvisuals2.json"); }

    public static float get(String key) {
        Float v = VALUES.get(key);
        if (v != null) return v;
        for (Opt o : OPTS) if (o.key.equals(key)) return o.def;
        return 0;
    }
    public static int i(String key) { return Math.round(get(key)); }
    public static boolean is(String key) { return get(key) > 0.5f; }
    public static void set(String key, float v) { VALUES.put(key, v); }
    public static int accent() { return ACCENT[Math.floorMod(i("accent"), ACCENT.length)]; }

    public static void load() {
        try {
            Map<String, Float> m = new Gson().fromJson(Files.readString(file()), new TypeToken<Map<String, Float>>() {}.getType());
            if (m != null) VALUES.putAll(m);
        } catch (Exception ignored) {}
    }
    public static void save() {
        try { Files.writeString(file(), new Gson().toJson(VALUES)); }
        catch (Exception e) { e.printStackTrace(); }
    }
    public static int nickRgb() {
        if (i("nickColor") == 5) return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 3000) / 3000f, 0.7f, 1f) & 0xFFFFFF;
        return COLOR[i("nickColor")];
    }
}
