package tfar.railgun.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tfar.railgun.RailGun;

@Mixin(Player.class)
public class PlayerMixin {
	@Inject(at = @At("RETURN"), method = "getProjectile",cancellable = true)
	private void init(ItemStack bow, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack original = cir.getReturnValue();
		if (original.isEmpty()) {
			if (bow.is(RailGun.RAIL_GUN)) {
				cir.setReturnValue(new ItemStack(Items.ARROW));
			}
		}
	}
}