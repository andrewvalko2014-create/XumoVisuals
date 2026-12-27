package dev.xumo.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class XumoConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("xumovisuals.json");
    public boolean hitParticles = true, damageNumbers = true, hitMarker = false, lowHealthWarning = true;
    public boolean customCrosshair = false, armorHud = true, potionHud = true, snow = false;
    public String selectedCosmetic = "None";
    private static XumoConfig INSTANCE = new XumoConfig();
    public static XumoConfig get() { return INSTANCE; }
    public static void load() { try { if (Files.exists(FILE)) INSTANCE = GSON.fromJson(Files.readString(FILE), XumoConfig.class); } catch (Exception ignored) { INSTANCE = new XumoConfig(); } if (INSTANCE == null) INSTANCE = new XumoConfig(); }
    public static void save() { try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception ignored) { } }
}
