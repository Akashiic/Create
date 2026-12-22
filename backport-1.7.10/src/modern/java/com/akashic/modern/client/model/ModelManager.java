package com.akashic.modern.client.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.client.resources.model.SimpleBakedModel;
import com.akashic.modern.neoforge.client.event.ModelEvent;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Carrega e monta os modelos do port a cada recarga de recursos: antes de o atlas de blocos ser montado lê os arquivos
 * e registra as texturas; depois transforma tudo em quads.
 */
public final class ModelManager {

    public static final ModelManager INSTANCE = new ModelManager();

    /** Pasta, dentro dos nossos recursos, dos modelos do jogo moderno que o 1.7.10 não tem. */
    private static final String VANILLA_MODELS = "port/vanilla/";
    private static final Logger LOG = LogManager.getLogger("Create");

    private record Key(String id, ModelRotation rotation) {}

    private final Set<String> extraModels = new HashSet<>();
    private final Set<String> extraSprites = ConcurrentHashMap.newKeySet();

    private Set<String> standalone = Set.of();
    private Map<String, UnbakedModel> unbaked = Map.of();
    private Map<Block, BlockStateModel> blockStates = Map.of();
    private Map<String, TextureAtlasSprite> sprites = Map.of();
    private final Map<Key, BakedModel> baked = new ConcurrentHashMap<>();
    private final Map<BlockState, BakedModel> byState = new ConcurrentHashMap<>();
    private final Map<Item, BakedModel> swappedItems = new ConcurrentHashMap<>();
    private final Map<String, BakedModel> swappedStandalone = new ConcurrentHashMap<>();
    private volatile BakedModel missing;
    private int generation;

    private ModelManager() {}

    /** Pede um modelo que nenhum bloco ou item cita, como as peças móveis. Precisa vir antes da primeira carga. */
    public void require(String id) {
        extraModels.add(ModelIds.normalize(id));
    }

    /** Pede uma textura que nenhum modelo cita, como as conectadas. Precisa vir antes de o atlas ser montado. */
    public void requireSprite(String texture) {
        extraSprites.add(ModelIds.sprite(texture));
    }

    /** Muda a cada recarga. Quem guarda dados derivados dos modelos compara para saber quando jogá-los fora. */
    public int generation() {
        return generation;
    }

    /** Um modelo solto, pelo arquivo. */
    public BakedModel getModel(String id) {
        String name = ModelIds.normalize(id);
        BakedModel swapped = swappedStandalone.get(name);
        return swapped != null ? swapped : bake(name, ModelRotation.NONE);
    }

    public BakedModel getModel(ModelResourceLocation name) {
        BakedModel model = new ModelMap(this).get(name);
        return model != null ? model : missing();
    }

    public BakedModel getModel(BlockState state) {
        BakedModel found = byState.get(state);
        if (found != null) return found;
        BlockStateModel states = blockStates.get(state.getBlock());
        if (states == null) {
            if (state.getBlock() instanceof ModernBlock || state.isAir()) return missing();
            BakedModel legacy = new LegacyBlockModel(state);
            byState.put(state, legacy);
            return legacy;
        }
        BakedModel model = states.resolve(state, this::bake, missing());
        // Se alguém trocou o modelo enquanto este era montado em outra thread, vale o dele.
        BakedModel earlier = byState.putIfAbsent(state, model);
        return earlier != null ? earlier : model;
    }

    /** Modelo do item, já escolhido pela pilha; {@code null} se for um item plano, que o próprio 1.7.10 desenha. */
    public BakedModel getItemModel(ItemStack stack) {
        if (stack.isEmpty()) return null;
        BakedModel swapped = swappedItems.get(stack.getItem());
        if (swapped != null) return swapped.resolve(stack);
        String id = itemModelId(stack.getItem());
        UnbakedModel model = unbaked.get(id);
        if (model == null || model.isGenerated()) return null;
        return bake(id, ModelRotation.NONE).resolve(stack);
    }

    /** Texturas de um item plano, da camada de baixo para a de cima. */
    public List<String> getItemLayers(Item item) {
        UnbakedModel model = load(itemModelId(item));
        return model != null && model.isGenerated() ? model.layers() : List.of();
    }

    /** Modelo do item antes de olhar a pilha. */
    BakedModel getItemModel(Item item) {
        BakedModel swapped = swappedItems.get(item);
        return swapped != null ? swapped : bake(itemModelId(item), ModelRotation.NONE);
    }

    /** Verdadeiro se o item é desenhado com um modelo do port, mesmo que o arquivo dele falte. */
    static boolean hasItemModel(Item item) {
        return itemModelId(item).startsWith("create:");
    }

    Set<String> standaloneModels() {
        return standalone;
    }

    void swap(BlockState state, BakedModel model) {
        byState.put(state, model);
    }

    void swap(Item item, BakedModel model) {
        swappedItems.put(item, model);
    }

    void swap(ResourceLocation standalone, BakedModel model) {
        swappedStandalone.put(standalone.toString(), model);
    }

    public static String itemModelId(Item item) {
        ResourceLocation name = new ResourceLocation(String.valueOf(Item.itemRegistry.getNameForObject(item)));
        return name.getResourceDomain() + ":item/" + name.getResourcePath();
    }

    public TextureAtlasSprite getSprite(String texture) {
        String name = ModelIds.sprite(texture);
        TextureAtlasSprite s = sprites.get(name);
        // Texturas que nenhum modelo cita, como as dos fluidos, foram pedidas direto ao atlas.
        if (s == null) s = Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getTextureExtry(name);
        return s != null ? s : missingSprite();
    }

    private static TextureAtlasSprite missingSprite() {
        return Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getAtlasSprite("missingno");
    }

    private BakedModel missing() {
        BakedModel m = missing;
        if (m == null) missing = m = new SimpleBakedModel.Builder().particle(missingSprite())
            .build();
        return m;
    }

    private BakedModel bake(String id, ModelRotation rotation) {
        Key key = new Key(id, rotation);
        BakedModel found = baked.get(key);
        if (found != null) return found;
        UnbakedModel source = unbaked.get(id);
        BakedModel model;
        if (source == null) model = missing();
        else {
            SimpleBakedModel.Builder builder = source
                .bake(rotation, name -> sprites.getOrDefault(name, missingSprite()));
            List<JsonObject> overrides = source.overrides();
            if (!overrides.isEmpty()) builder.override(stack -> override(overrides, stack));
            model = builder.build();
        }
        baked.put(key, model);
        return model;
    }

    private BakedModel override(List<JsonObject> overrides, ItemStack stack) {
        // Vale a última regra cujos limites foram todos alcançados.
        for (int i = overrides.size() - 1; i >= 0; i--) {
            boolean match = true;
            for (Map.Entry<String, JsonElement> e : overrides.get(i)
                .getAsJsonObject("predicate")
                .entrySet())
                match &= ItemPredicates.get(e.getKey(), stack) >= e.getValue()
                    .getAsDouble();
            if (match) return bake(
                ModelIds.normalize(
                    overrides.get(i)
                        .get("model")
                        .getAsString()),
                ModelRotation.NONE);
        }
        return null;
    }

    // Carga

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        long start = System.nanoTime();
        ModelIds.reload();
        unbaked = new HashMap<>();
        blockStates = new HashMap<>();
        Set<ModelResourceLocation> additional = new HashSet<>();
        ModLoader.postEvent(new ModelEvent.RegisterAdditional(additional));
        standalone = new HashSet<>(extraModels);
        for (ModelResourceLocation name : additional) standalone.add(
            name.id()
                .toString());
        Set<String> wanted = new HashSet<>(standalone);
        for (Object o : Block.blockRegistry) {
            if (!(o instanceof ModernBlock block)) continue;
            ResourceLocation name = new ResourceLocation(Block.blockRegistry.getNameForObject(block));
            JsonObject json = readOwnOrModern(name.getResourceDomain(), "blockstates/" + name.getResourcePath() + ".json");
            if (json == null) continue;
            BlockStateModel states = new BlockStateModel(json);
            blockStates.put(block, states);
            states.collectModels(wanted);
        }
        for (Object o : Item.itemRegistry) {
            if (hasItemModel((Item) o)) wanted.add(itemModelId((Item) o));
        }
        Deque<String> queue = new ArrayDeque<>(wanted);
        while (!queue.isEmpty()) {
            String id = queue.pop();
            if (unbaked.containsKey(id)) continue;
            UnbakedModel model = load(id);
            if (model == null) continue;
            unbaked.put(id, model);
            for (JsonObject o : model.overrides()) queue.add(
                ModelIds.normalize(
                    o.get("model")
                        .getAsString()));
        }
        Set<String> textures = new HashSet<>(extraSprites);
        for (UnbakedModel m : unbaked.values()) m.collectTextures(textures);
        Map<String, TextureAtlasSprite> found = new HashMap<>();
        for (String t : textures) found.put(t, (TextureAtlasSprite) event.map.registerIcon(t));
        sprites = found;
        LOG.info(
            "{} modelos, {} blocos e {} texturas lidos em {} ms",
            unbaked.size(),
            blockStates.size(),
            textures.size(),
            (System.nanoTime() - start) / 1_000_000);
    }

    /** Vem antes do aviso de que o atlas está pronto, na ordem do jogo moderno. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        baked.clear();
        byState.clear();
        LegacyBlockModel.clearCache();
        swappedItems.clear();
        swappedStandalone.clear();
        missing = null;
        generation++;
        // Na primeira vez, antes de os mods terminarem de carregar, o 1.7.10 ainda não acha os arquivos.
        if (nothingRead()) return;
        ModLoader.postEvent(new ModelEvent.ModifyBakingResult(new ModelMap(this)));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void afterEverything(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() == 0 && !nothingRead())
            ModLoader.postEvent(new ModelEvent.BakingCompleted(this, new ModelMap(this)));
    }

    private boolean nothingRead() {
        return unbaked.isEmpty() && blockStates.isEmpty();
    }

    private UnbakedModel load(String id) {
        UnbakedModel known = unbaked.get(id);
        if (known != null) return known;
        try {
            JsonObject json = readModel(id);
            return json == null ? null : new UnbakedModel(id, json, new UnbakedModel.Source() {

                @Override
                public JsonObject json(String parent) {
                    JsonObject j = readModel(parent);
                    if (j == null) throw new IllegalStateException("Falta o modelo pai " + parent);
                    return j;
                }

                @Override
                public List<String> lines(String file) {
                    return readLines(new ResourceLocation(file));
                }
            });
        } catch (RuntimeException e) {
            LOG.error("Não deu para carregar o modelo {}", id, e);
            return null;
        }
    }

    private static JsonObject readModel(String id) {
        ResourceLocation loc = new ResourceLocation(id);
        String file = loc.getResourcePath() + ".json";
        if (!loc.getResourceDomain()
            .equals("minecraft")) return readOwnOrModern(loc.getResourceDomain(), "models/" + file);
        ResourceLocation ours = new ResourceLocation("create", VANILLA_MODELS + file);
        return readJson(exists(ours) ? ours : new ResourceLocation(ModelIds.MODERN, "models/" + file));
    }

    /** Os blocos do jogo moderno que registramos por conta própria só têm arquivos no jar dele. */
    private static JsonObject readOwnOrModern(String domain, String file) {
        ResourceLocation own = new ResourceLocation(domain, file), modern = new ResourceLocation(ModelIds.MODERN, file);
        return readJson(!exists(own) && exists(modern) ? modern : own);
    }

    private static boolean exists(ResourceLocation location) {
        try (BufferedReader reader = open(location)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static JsonObject readJson(ResourceLocation location) {
        try (BufferedReader reader = open(location)) {
            return new JsonParser().parse(reader)
                .getAsJsonObject();
        } catch (IOException e) {
            LOG.warn("Arquivo não encontrado: {}", location);
            return null;
        }
    }

    private static List<String> readLines(ResourceLocation location) {
        try (BufferedReader reader = open(location)) {
            return reader.lines()
                .toList();
        } catch (IOException e) {
            LOG.warn("Arquivo não encontrado: {}", location);
            return Collections.emptyList();
        }
    }

    private static BufferedReader open(ResourceLocation location) throws IOException {
        return new BufferedReader(
            new InputStreamReader(
                Minecraft.getMinecraft()
                    .getResourceManager()
                    .getResource(location)
                    .getInputStream(),
                StandardCharsets.UTF_8));
    }
}
