package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.block.model.ItemTransform;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.resources.model.SimpleBakedModel;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Um modelo JSON com os pais já resolvidos, antes de saber onde cada textura ficou no atlas. */
final class UnbakedModel {

    /** Lê outros arquivos durante a montagem. */
    interface Source {

        JsonObject json(String id);

        List<String> lines(String file);
    }

    final String id;
    /** Do modelo pedido até a raiz da cadeia de pais. */
    private final List<JsonObject> chain = new ArrayList<>();
    private final Map<String, String> textures = new HashMap<>();
    private final Map<String, UnbakedModel> children = new LinkedHashMap<>();
    private ObjGeometry obj;

    UnbakedModel(String id, JsonObject json, Source source) {
        this.id = id;
        for (JsonObject j = json; j != null;) {
            chain.add(j);
            if (chain.size() > 32) throw new IllegalStateException("Cadeia de pais em círculo: " + id);
            j = j.has("parent") ? source.json(ModelIds.normalize(string(j, "parent"))) : null;
        }
        for (int i = chain.size() - 1; i >= 0; i--) {
            JsonObject t = chain.get(i)
                .getAsJsonObject("textures");
            if (t != null) for (Map.Entry<String, JsonElement> e : t.entrySet()) textures.put(
                e.getKey(),
                e.getValue()
                    .getAsString());
        }
        JsonObject loaded = nearest("loader");
        if (loaded == null) return;
        switch (string(loaded, "loader")) {
            case "neoforge:obj" -> {
                String file = string(nearest("model"), "model");
                String folder = file.substring(0, file.lastIndexOf('/') + 1);
                obj = new ObjGeometry(
                    source.lines(file),
                    name -> source.lines(name.contains(":") ? name : folder + name));
            }
            case "neoforge:composite" -> {
                for (Map.Entry<String, JsonElement> e : loaded.getAsJsonObject("children")
                    .entrySet())
                    children.put(
                        e.getKey(),
                        new UnbakedModel(
                            id + "#" + e.getKey(),
                            e.getValue()
                                .getAsJsonObject(),
                            source));
            }
            default -> throw new IllegalStateException("Carregador desconhecido em " + id);
        }
    }

    private static String string(JsonObject json, String key) {
        return json.get(key)
            .getAsString();
    }

    private JsonObject nearest(String key) {
        for (JsonObject j : chain) if (j.has(key)) return j;
        return null;
    }

    private boolean flag(String key, boolean fallback) {
        JsonObject j = nearest(key);
        return j == null ? fallback
            : j.get(key)
                .getAsBoolean();
    }

    /** Segue as referências "#nome" até a textura. */
    private String texture(String ref) {
        for (int i = 0; ref != null && ref.startsWith("#"); i++) {
            if (i > 16) return null;
            ref = textures.get(ref.substring(1));
        }
        return ref;
    }

    void collectTextures(Set<String> out) {
        for (String t : textures.values()) {
            String resolved = texture(t);
            if (resolved != null) out.add(ModelIds.sprite(resolved));
        }
        for (UnbakedModel child : children.values()) child.collectTextures(out);
    }

    /** Um item plano, feito só das texturas "layer0", "layer1"… */
    boolean isFlat() {
        return obj == null && children.isEmpty()
            && nearest("elements") == null
            && chain.get(chain.size() - 1)
                .has("create_port:generated");
    }

    /** Texturas "layer0", "layer1"… de um item plano. */
    List<String> layers() {
        List<String> layers = new ArrayList<>();
        for (int i = 0; textures.containsKey("layer" + i); i++) layers.add(texture("#layer" + i));
        return layers;
    }

    List<JsonObject> overrides() {
        List<JsonObject> out = new ArrayList<>();
        JsonObject j = chain.get(0);
        if (j.has("overrides")) for (JsonElement e : j.getAsJsonArray("overrides")) out.add(e.getAsJsonObject());
        return out;
    }

    ItemTransforms transforms() {
        Map<ItemDisplayContext, ItemTransform> found = new EnumMap<>(ItemDisplayContext.class);
        for (JsonObject j : chain) if (j.has("display")) {
            JsonObject display = j.getAsJsonObject("display");
            for (ItemDisplayContext c : ItemDisplayContext.values())
                if (!found.containsKey(c) && display.has(c.getSerializedName()))
                    found.put(c, ItemTransform.parse(display.getAsJsonObject(c.getSerializedName())));
        }
        return new ItemTransforms(found);
    }

    SimpleBakedModel.Builder bake(ModelRotation rotation, Function<String, TextureAtlasSprite> atlas) {
        JsonObject gui = nearest("gui_light");
        SimpleBakedModel.Builder out = new SimpleBakedModel.Builder().ambientOcclusion(flag("ambientocclusion", true))
            .blockLight(gui == null || !string(gui, "gui_light").equals("front"))
            .transforms(transforms())
            .particle(atlas.apply(particle()));
        if (isFlat()) FlatItemBaker.bake(
            out.gui3d(false),
            layers().stream()
                .map(t -> atlas.apply(ModelIds.sprite(t)))
                .toList(),
            rotation);
        else bakeInto(out, ChunkLayer.DEFAULT, rotation, atlas);
        return out;
    }

    /** Nome, no atlas, da textura dos pedacinhos que voam quando a peça quebra. */
    String particle() {
        return spriteOf(isFlat() && !textures.containsKey("particle") ? "#layer0" : "#particle");
    }

    private String spriteOf(String ref) {
        String t = texture(ref);
        return t == null ? "missingno" : ModelIds.sprite(t);
    }

    private void bakeInto(SimpleBakedModel.Builder out, ChunkLayer inherited, ModelRotation rotation,
        Function<String, TextureAtlasSprite> atlas) {
        JsonObject type = nearest("render_type");
        ChunkLayer layer = type == null ? inherited : ChunkLayer.byName(string(type, "render_type"));
        boolean ao = flag("ambientocclusion", true);
        Matrix4f matrix = rotation.matrix();
        if (obj != null) {
            obj.bake(
                out,
                layer,
                matrix,
                flag("flip_v", false),
                flag("automatic_culling", true),
                flag("shade_quads", true),
                ao,
                ref -> atlas.apply(spriteOf(ref)));
            return;
        }
        for (UnbakedModel child : children.values()) child.bakeInto(out, layer, rotation, atlas);
        if (!children.isEmpty()) return;
        JsonObject withElements = nearest("elements");
        if (withElements == null) return;
        for (JsonElement e : withElements.getAsJsonArray("elements"))
            bakeElement(out, layer, e.getAsJsonObject(), rotation, matrix, ao, atlas);
    }

    private void bakeElement(SimpleBakedModel.Builder out, ChunkLayer layer, JsonObject element,
        ModelRotation rotation, Matrix4f matrix, boolean ao, Function<String, TextureAtlasSprite> atlas) {
        Vector3f from = vector(element.getAsJsonArray("from")), to = vector(element.getAsJsonArray("to"));
        boolean shade = !element.has("shade") || element.get("shade")
            .getAsBoolean();
        JsonObject extra = element.getAsJsonObject("neoforge_data");
        boolean geometric = extra != null && extra.has("calculate_normals")
            && extra.get("calculate_normals")
                .getAsBoolean();
        QuadBaker.Rotation own = null;
        if (element.has("rotation")) {
            JsonObject r = element.getAsJsonObject("rotation");
            own = new QuadBaker.Rotation(
                vector(r.getAsJsonArray("origin")).div(16),
                Direction.Axis.byName(string(r, "axis")),
                r.get("angle")
                    .getAsFloat(),
                r.has("rescale") && r.get("rescale")
                    .getAsBoolean());
        }
        for (Map.Entry<String, JsonElement> e : element.getAsJsonObject("faces")
            .entrySet()) {
            Direction face = Direction.byName(e.getKey());
            JsonObject f = e.getValue()
                .getAsJsonObject();
            float[] rect = QuadBaker.defaultUv(from, to, face);
            if (f.has("uv")) {
                JsonArray a = f.getAsJsonArray("uv");
                for (int i = 0; i < 4; i++) rect[i] = a.get(i)
                    .getAsFloat();
            }
            int turn = f.has("rotation") ? f.get("rotation")
                .getAsInt() : 0;
            int tint = f.has("tintindex") ? f.get("tintindex")
                .getAsInt() : -1;
            Direction cull = f.has("cullface") ? Direction.byName(string(f, "cullface")) : null;
            out.add(
                layer,
                rotation.rotate(cull),
                QuadBaker.bake(
                    from,
                    to,
                    face,
                    new QuadBaker.FaceUv(rect, turn),
                    tint,
                    atlas.apply(spriteOf(string(f, "texture"))),
                    own,
                    shade,
                    ao,
                    geometric,
                    rotation,
                    matrix));
        }
    }

    private static Vector3f vector(JsonArray a) {
        return new Vector3f(
            a.get(0)
                .getAsFloat(),
            a.get(1)
                .getAsFloat(),
            a.get(2)
                .getAsFloat());
    }
}
