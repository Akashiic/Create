package net.createmod.catnip.event;

import net.createmod.catnip.lang.LangNumberFormat;
import net.createmod.ponder.PonderClient;
import com.akashic.modern.server.packs.resources.ResourceManager;
import com.akashic.modern.server.packs.resources.ResourceManagerReloadListener;

public class ClientResourceReloadListener implements ResourceManagerReloadListener {
	@Override
	public void onResourceManagerReload(ResourceManager resourceManager) {
		LangNumberFormat.numberFormat.update();
		PonderClient.invalidateRenderers();
	}
}
