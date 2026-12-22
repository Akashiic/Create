package net.createmod.catnip.outliner;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.world.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class ItemOutline extends Outline {

	protected Vec3 pos;
	protected ItemStack stack;

	public ItemOutline(Vec3 pos, ItemStack stack) {
		this.pos = pos;
		this.stack = stack;
	}

	@Override
	public void render(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, float pt) {
		Minecraft mc = Minecraft.getMinecraft();
		ms.pushPose();

		ms.translate(pos.x - camera.x, pos.y - camera.y, pos.z - camera.z);
		ms.scale(params.alpha, params.alpha, params.alpha);

		mc.getItemRenderer().render(stack, ItemDisplayContext.FIXED, false, ms,
			buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
			mc.getItemRenderer().getModel(stack, null, null, 0));

		ms.popPose();
	}
}
