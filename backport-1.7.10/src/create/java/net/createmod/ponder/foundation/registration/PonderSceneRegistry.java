package net.createmod.ponder.foundation.registration;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.GZIPInputStream;

import javax.annotation.Nullable;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;

import net.createmod.ponder.Ponder;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.registration.SceneRegistryAccess;
import net.createmod.ponder.api.registration.StoryBoardEntry;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtAccounter;
import com.akashic.modern.nbt.NbtIo;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.server.packs.resources.Resource;
import com.akashic.modern.server.packs.resources.ResourceManager;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.akashic.modern.client.resources.ClientResources;
import com.akashic.modern.ext.LevelExt;

public class PonderSceneRegistry implements SceneRegistryAccess {

	private final PonderLocalization localization;
	private final Multimap<ResourceLocation, StoryBoardEntry> scenes;

	private boolean allowRegistration = true;

	public PonderSceneRegistry(PonderLocalization localization) {
		this.localization = localization;
		scenes = LinkedHashMultimap.create();
	}

	public void clearRegistry() {
		scenes.clear();
		allowRegistration = true;
	}

	//

	public void addStoryBoard(StoryBoardEntry entry) {
		if (!allowRegistration)
			throw new IllegalStateException("Registration Phase has already ended!");

		scenes.put(entry.getComponent(), entry);
	}

	//

	@Override
	public Collection<Map.Entry<ResourceLocation, StoryBoardEntry>> getRegisteredEntries() {
		return scenes.entries();
	}

	@Override
	public boolean doScenesExistForId(ResourceLocation id) {
		return scenes.containsKey(id);
	}

	//

	@Override
	public List<PonderScene> compile(ResourceLocation id) {
		if (PonderIndex.editingModeActive())
			PonderIndex.reload();

		Collection<StoryBoardEntry> entries = scenes.get(id);

		if (entries.isEmpty()) return Collections.emptyList();

		return compile(entries);

	}

	@Override
	public List<PonderScene> compile(Collection<StoryBoardEntry> entries) {
		if (PonderIndex.editingModeActive()) {
			localization.clearShared();
			PonderIndex.gatherSharedText();
		}

		List<PonderScene> scenes = new ArrayList<>();

		for (StoryBoardEntry storyBoard : entries) {
			StructureTemplate activeTemplate = loadSchematic(storyBoard.getSchematicLocation());
			PonderLevel level = new PonderLevel(BlockPos.ZERO, Minecraft.getMinecraft().theWorld);
			activeTemplate.placeInWorld(level, BlockPos.ZERO, BlockPos.ZERO, new StructurePlaceSettings(), level.rand,
				LevelExt.UPDATE_CLIENTS);
			level.createBackup();
			PonderScene scene = compileScene(localization, storyBoard, level);
			scene.begin();
			scenes.add(scene);
		}

		return scenes;
	}

	public static PonderScene compileScene(PonderLocalization localization, StoryBoardEntry sb, PonderLevel level) {
		PonderScene scene = new PonderScene(level, localization, sb.getNamespace(), sb.getComponent(), sb.getTags(),
			sb.getOrderingEntries());
		SceneBuilder builder = scene.builder();
		sb.getBoard().program(builder, scene.getSceneBuildingUtil());
		return scene;
	}

	public static StructureTemplate loadSchematic(ResourceLocation location) {
		return loadSchematic(ClientResources.INSTANCE, location);
	}

	public static StructureTemplate loadSchematic(ResourceManager resourceManager, ResourceLocation location) {
		String namespace = location.getNamespace();
		String path = "ponder/" + location.getPath() + ".nbt";
		ResourceLocation location1 = new ResourceLocation(namespace, path);

		Optional<Resource> optionalResource = resourceManager.getResource(location1);
		if (optionalResource.isEmpty()) {
			Ponder.LOGGER.error("Ponder schematic missing: " + location1);

			return new StructureTemplate();
		}

		Resource resource = optionalResource.get();
		try (InputStream inputStream = resource.open()) {
			return loadSchematic(inputStream);
		} catch (IOException e) {
			Ponder.LOGGER.error("Failed to read ponder schematic: " + location1, e);
		}

		return new StructureTemplate();
	}

	public static StructureTemplate loadSchematic(InputStream resourceStream) throws IOException {
		StructureTemplate t = new StructureTemplate();
		DataInputStream stream = new DataInputStream(new BufferedInputStream(new GZIPInputStream(resourceStream)));
		NBTTagCompound nbt = NbtIo.read(stream, NbtAccounter.create(0x20000000L));
		//t.load(Minecraft.getMinecraft().theWorld.holderLookup(Registries.BLOCK), nbt);
		t.load(BuiltInRegistries.BLOCK.asLookup(), nbt);
		return t;
	}
}
