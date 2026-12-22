package net.createmod.catnip.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.inventory.InventoryMenu;
import com.akashic.modern.client.model.ModelManager;

public class StitchedSprite {
	private static final Map<ResourceLocation, List<StitchedSprite>> ALL = new ConcurrentHashMap<>();

	protected final ResourceLocation atlasLocation;
	protected final ResourceLocation location;
	protected TextureAtlasSprite sprite;

	public StitchedSprite(ResourceLocation atlas, ResourceLocation location) {
		atlasLocation = atlas;
		this.location = location;
		ALL.computeIfAbsent(atlasLocation, $ -> Collections.synchronizedList(new ArrayList<>())).add(this);
		ModelManager.INSTANCE.requireSprite(location.toString());
	}

	public StitchedSprite(ResourceLocation location) {
		this(InventoryMenu.BLOCK_ATLAS, location);
	}

	public static void onTextureStitchPost(TextureMap atlas) {
		ResourceLocation atlasLocation = atlas.location();
		List<StitchedSprite> sprites = ALL.get(atlasLocation);
		if (sprites != null) {
			for (StitchedSprite sprite : sprites) {
				sprite.loadSprite(atlas);
			}
		}
	}

	protected void loadSprite(TextureMap atlas) {
		sprite = atlas.getSprite(location);
	}

	public ResourceLocation getAtlasLocation() {
		return atlasLocation;
	}

	public ResourceLocation getLocation() {
		return location;
	}

	public TextureAtlasSprite get() {
		return sprite;
	}
}
