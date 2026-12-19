package rbasamoyai.createbigcannons.rotary.cannon;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws nothing: the icon is drawn by {@link CasingBoxBlockVisual}. It only exists because some mods
 * (Entity Culling) ask the game for the renderer of every block entity and crash when there is none.
 */
public class CasingBoxRenderer implements BlockEntityRenderer<CasingBoxBlockEntity> {

	public CasingBoxRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(CasingBoxBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
	}

}
