package net.hollowed.pinpoint.util.data;

import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.hollowed.pinpoint.Pinpoint;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class GlobeBiomeTintListener implements ResourceManagerReloadListener {
    private static final Map<Identifier, String> transforms = new HashMap<>();

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        manager.listResources("tints", path -> path.getPath().endsWith("globe_biome_tints.json")).keySet().forEach(id -> {
            if (manager.getResource(id).isPresent()) {
                try (InputStream stream = manager.getResource(id).get().open()) {
                    JsonObject json = GsonHelper.parse(new InputStreamReader(stream, StandardCharsets.UTF_8));
                    DataResult<GlobeBiomeTintData> result = GlobeBiomeTintData.CODEC.parse(JsonOps.INSTANCE, json);

                    result.resultOrPartial(Pinpoint.LOGGER::error).ifPresent(data -> transforms.putAll(data.map()));
                } catch (Exception e) {
                    Pinpoint.LOGGER.error("Failed to load transform for {}: {}", id, e.getMessage());
                }
            }
        });
    }

    public static int getTint(Identifier identifier) {
        return Pinpoint.hexToDecimal(transforms.get(identifier));
    }
}