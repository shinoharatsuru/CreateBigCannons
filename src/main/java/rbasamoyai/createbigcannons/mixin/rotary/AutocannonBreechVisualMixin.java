package rbasamoyai.createbigcannons.mixin.rotary;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import rbasamoyai.createbigcannons.rotary.cannon.RotaryBreechBlockEntity;
import rbasamoyai.createbigcannons.rotary.casing.CasingBoxHolder;
import rbasamoyai.createbigcannons.rotary.casing.CasingBoxVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AbstractAutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechVisual;

/** Draws the casing box next to CBC's own breech visual (client only). */
@Mixin(value = AutocannonBreechVisual.class, remap = false)
public abstract class AutocannonBreechVisualMixin extends AbstractBlockEntityVisual<AbstractAutocannonBreechBlockEntity> {

	@Unique private CasingBoxVisual cbcrotarycannon$box;

	protected AutocannonBreechVisualMixin(VisualizationContext ctx, AbstractAutocannonBreechBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void cbcrotarycannon$init(VisualizationContext ctx, AbstractAutocannonBreechBlockEntity blockEntity, float partialTick, CallbackInfo ci) {
		// the rotary breech body is 14 wide, CBC's is 8: keep the box touching the body, not inside it
		float distance = blockEntity instanceof RotaryBreechBlockEntity ? 11f / 16f : 10f / 16f;
		this.cbcrotarycannon$box = new CasingBoxVisual(
			model -> this.instancerProvider().instancer(InstanceTypes.ORIENTED, model),
			this.getVisualPosition(), this.blockState.getValue(BlockStateProperties.FACING), distance);
		this.cbcrotarycannon$update();
	}

	@Unique
	private void cbcrotarycannon$update() {
		if (this.cbcrotarycannon$box == null) return;
		ItemStack box = this.blockEntity instanceof CasingBoxHolder holder ? holder.cbcrotarycannon$getBox() : ItemStack.EMPTY;
		this.cbcrotarycannon$box.update(box);
	}

	@Inject(method = "beginFrame", at = @At("TAIL"))
	private void cbcrotarycannon$frame(DynamicVisual.Context ctx, CallbackInfo ci) {
		this.cbcrotarycannon$update();
	}

	@Inject(method = "updateLight", at = @At("TAIL"))
	private void cbcrotarycannon$light(float partialTick, CallbackInfo ci) {
		if (this.cbcrotarycannon$box == null) return;
		for (OrientedInstance inst : this.cbcrotarycannon$box.instances()) this.relight(this.pos, inst);
	}

	@Inject(method = "_delete", at = @At("TAIL"))
	private void cbcrotarycannon$delete(CallbackInfo ci) {
		if (this.cbcrotarycannon$box == null) return;
		for (OrientedInstance inst : this.cbcrotarycannon$box.instances()) inst.delete();
	}

	@Inject(method = "collectCrumblingInstances", at = @At("TAIL"))
	private void cbcrotarycannon$crumble(Consumer<Instance> consumer, CallbackInfo ci) {
		if (this.cbcrotarycannon$box == null) return;
		for (OrientedInstance inst : this.cbcrotarycannon$box.instances()) consumer.accept(inst);
	}

}
