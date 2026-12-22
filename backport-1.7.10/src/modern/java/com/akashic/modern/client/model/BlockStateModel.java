package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Um arquivo de blockstates: diz quais modelos, e girados como, cada estado usa. */
final class BlockStateModel {

    record Ref(String model, ModelRotation rotation, int weight) {}

    private interface Condition {

        boolean test(BlockState state);
    }

    private record Rule(Condition when, List<Ref> refs) {}

    private final List<Rule> rules = new ArrayList<>();
    private final boolean multipart;

    BlockStateModel(JsonObject json) {
        multipart = json.has("multipart");
        if (multipart) {
            for (JsonElement e : json.getAsJsonArray("multipart")) {
                JsonObject part = e.getAsJsonObject();
                JsonObject when = part.getAsJsonObject("when");
                rules.add(new Rule(when == null ? s -> true : all(when), refs(part.get("apply"))));
            }
            return;
        }
        for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("variants")
            .entrySet()) {
            List<Condition> terms = new ArrayList<>();
            for (String pair : e.getKey()
                .split(",")) {
                int eq = pair.indexOf('=');
                if (eq > 0) terms.add(equals(pair.substring(0, eq), pair.substring(eq + 1)));
            }
            rules.add(
                new Rule(
                    s -> terms.stream()
                        .allMatch(t -> t.test(s)),
                    refs(e.getValue())));
        }
    }

    private static Condition all(JsonObject when) {
        List<Condition> terms = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : when.entrySet()) {
            if (e.getKey()
                .equals("OR")
                || e.getKey()
                    .equals("AND")) {
                List<Condition> inner = new ArrayList<>();
                for (JsonElement i : e.getValue()
                    .getAsJsonArray()) inner.add(all(i.getAsJsonObject()));
                boolean any = e.getKey()
                    .equals("OR");
                terms.add(
                    s -> any ? inner.stream()
                        .anyMatch(t -> t.test(s))
                        : inner.stream()
                            .allMatch(t -> t.test(s)));
            } else terms.add(
                equals(
                    e.getKey(),
                    e.getValue()
                        .getAsString()));
        }
        return s -> terms.stream()
            .allMatch(t -> t.test(s));
    }

    private static Condition equals(String name, String values) {
        Set<String> accepted = Set.of(values.split("\\|"));
        return s -> {
            for (Property<?> p : s.getProperties()) if (p.getName()
                .equals(name)) return accepted.contains(s.valueName(p));
            return false;
        };
    }

    private static List<Ref> refs(JsonElement json) {
        List<Ref> out = new ArrayList<>();
        if (json.isJsonArray()) for (JsonElement e : json.getAsJsonArray()) out.add(ref(e.getAsJsonObject()));
        else out.add(ref(json.getAsJsonObject()));
        return out;
    }

    private static Ref ref(JsonObject j) {
        return new Ref(
            ModelIds.normalize(
                j.get("model")
                    .getAsString()),
            new ModelRotation(number(j, "x", 0), number(j, "y", 0), j.has("uvlock") && j.get("uvlock")
                .getAsBoolean()),
            number(j, "weight", 1));
    }

    private static int number(JsonObject j, String key, int fallback) {
        return j.has(key) ? j.get(key)
            .getAsInt() : fallback;
    }

    void collectModels(Set<String> out) {
        for (Rule rule : rules) for (Ref ref : rule.refs) out.add(ref.model);
    }

    BakedModel resolve(BlockState state, BiFunction<String, ModelRotation, BakedModel> baker, BakedModel missing) {
        List<BakedModel> parts = new ArrayList<>();
        for (Rule rule : rules) {
            if (!rule.when.test(state)) continue;
            List<BakedModel> options = new ArrayList<>();
            for (Ref ref : rule.refs) {
                BakedModel m = baker.apply(ref.model, ref.rotation);
                for (int i = 0; i < ref.weight; i++) options.add(m);
            }
            parts.add(options.size() == 1 ? options.get(0) : new Composite(options, true));
            if (!multipart) break;
        }
        return parts.isEmpty() ? missing : parts.size() == 1 ? parts.get(0) : new Composite(parts, false);
    }

    /** Junta modelos: sorteia um deles pela posição, ou desenha todos. */
    private record Composite(List<BakedModel> models, boolean random) implements BakedModel {

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand, ModelData data,
            RenderType type) {
            if (random) return models.get(Math.max(0, Math.abs((int) rand.nextLong()) % models.size()))
                .getQuads(state, side, rand, data, type);
            List<BakedQuad> all = new ArrayList<>();
            long seed = rand.nextLong();
            for (BakedModel m : models) {
                rand.setSeed(seed);
                all.addAll(m.getQuads(state, side, rand, data, type));
            }
            return all;
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, Random rand, ModelData data) {
            return ChunkRenderTypeSet.union(
                models.stream()
                    .map(m -> m.getRenderTypes(state, rand, data))
                    .toList());
        }

        @Override
        public ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
            for (BakedModel m : models) data = m.getModelData(level, pos, state, data);
            return data;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return models.get(0)
                .useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return true;
        }

        @Override
        public boolean usesBlockLight() {
            return models.get(0)
                .usesBlockLight();
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return models.get(0)
                .getParticleIcon();
        }

        @Override
        public ItemTransforms getTransforms() {
            return models.get(0)
                .getTransforms();
        }
    }
}
