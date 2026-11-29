package com.cybersicilian.exile_core.families;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.ModList;

/** Checks declared members against the actual loaded item registry and its resolved tags; members of mods that aren't loaded are skipped. */
public final class FamilyTable extends SimpleJsonResourceReloadListener {
    public static final FamilyTable INSTANCE = new FamilyTable();
    private Map<ResourceLocation, JsonElement> files = Map.of();
    private FamilyTable() { super(new Gson(), "exile/families"); }
    /** Declared members that are wrong: an item missing from a loaded mod, a missing tag, or an invalid manifest. */
    public List<String> gaps() {
        List<String> gaps = new ArrayList<>();
        audit(gaps, new ArrayList<>());
        return List.copyOf(gaps);
    }

    /** Inventory still to do: required members a variant doesn't list yet. Not a gap in any mod. */
    public List<String> unlisted() {
        List<String> unlisted = new ArrayList<>();
        audit(new ArrayList<>(), unlisted);
        return List.copyOf(unlisted);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        this.files = Map.copyOf(files);
    }

    private void audit(List<String> gaps, List<String> unlisted) {
        if (files.isEmpty()) gaps.add("No family manifest loaded");
        files.forEach((file, json) -> {
            try {
                JsonObject root = json.getAsJsonObject();
                if (root.get("version").getAsInt() != 1) throw new IllegalArgumentException("unknown version");
                for (var family : root.getAsJsonObject("families").entrySet()) {
                    JsonObject spec = family.getValue().getAsJsonObject();
                    if (spec.getAsJsonObject("variants").isEmpty()) unlisted.add(family.getKey() + ": no variants inventoried");
                    for (var variant : spec.getAsJsonObject("variants").entrySet()) {
                        String prefix = family.getKey() + "/" + variant.getKey();
                        JsonObject members = variant.getValue().getAsJsonObject().getAsJsonObject("members");
                        for (JsonElement required : spec.getAsJsonArray("required")) {
                            String name = required.getAsString();
                            if (!members.has(name)) {
                                unlisted.add(prefix + ": unlisted " + name);
                                continue;
                            }
                            checkMember(gaps, prefix + "/" + name, members.getAsJsonObject(name));
                        }
                    }
                }
            } catch (RuntimeException ex) {
                gaps.add(file + ": invalid family manifest: " + ex.getMessage());
            }
        });
    }

    private static void checkMember(List<String> gaps, String prefix, JsonObject member) {
        ResourceLocation id = ResourceLocation.parse(member.get("item").getAsString());
        // A member from a mod this run doesn't load (Core's own GameTest server loads only Core) is not a gap here.
        if (!ModList.get().isLoaded(id.getNamespace())) return;
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            gaps.add(prefix + ": missing item " + id);
            return;
        }
        var holder = BuiltInRegistries.ITEM.getHolderOrThrow(
                net.minecraft.resources.ResourceKey.create(Registries.ITEM, id));
        if (member.has("tags")) for (JsonElement tag : member.getAsJsonArray("tags")) {
            ResourceLocation tagId = ResourceLocation.parse(tag.getAsString());
            if (!ModList.get().isLoaded(tagId.getNamespace()) && !"c".equals(tagId.getNamespace())) continue; // its mod isn't here
            if (!holder.is(TagKey.create(Registries.ITEM, tagId))) gaps.add(prefix + ": missing tag " + tagId);
        }
    }
}
