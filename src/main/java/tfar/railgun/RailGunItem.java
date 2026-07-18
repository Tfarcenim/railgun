package tfar.railgun;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class RailGunItem extends CrossbowItem {
    public RailGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!player.getProjectile(itemStack).isEmpty()) {
            player.startUsingItem(interactionHand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int i) {
        if (!level.isClientSide()) {

            CrossbowItem.ChargingSounds chargingSounds = this.getChargingSounds(itemStack);

            if (!isCharged(itemStack) && tryLoadProjectiles(livingEntity, itemStack)) {
                chargingSounds.end()
                        .ifPresent(
                                holder -> level.playSound(
                                        null,
                                        livingEntity.getX(),
                                        livingEntity.getY(),
                                        livingEntity.getZ(),
                                        holder.value(),
                                        livingEntity.getSoundSource(),
                                        1.0F,
                                        1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F
                                )
                        );
            }
            ChargedProjectiles chargedProjectiles = itemStack.get(DataComponents.CHARGED_PROJECTILES);
            if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
                for (int j = 0; j < 16; j++) {
                    this.performShooting(level, livingEntity, InteractionHand.MAIN_HAND, itemStack, getShootingPower(chargedProjectiles), 1.0F, null);
                }
                itemStack.hurtAndBreak(1, livingEntity, InteractionHand.MAIN_HAND);
            }
        }
    }

    public void performShooting(
            Level level, LivingEntity livingEntity, InteractionHand interactionHand, ItemStack itemStack, float f, float g, @Nullable LivingEntity livingEntity2
    ) {
        if (level instanceof ServerLevel serverLevel) {
            ChargedProjectiles chargedProjectiles = itemStack.get(DataComponents.CHARGED_PROJECTILES);
            if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
                this.shoot(serverLevel, livingEntity, interactionHand, itemStack, chargedProjectiles.getItems(), f, g, livingEntity instanceof Player, livingEntity2);
                if (livingEntity instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.SHOT_CROSSBOW.trigger(serverPlayer, itemStack);
                    serverPlayer.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
                }
            }
        }
    }


    protected void shoot(
            ServerLevel serverLevel,
            LivingEntity livingEntity,
            InteractionHand interactionHand,
            ItemStack itemStack,
            List<ItemStack> list,
            float f,
            float g,
            boolean bl,
            @Nullable LivingEntity livingEntity2
    ) {
        float h = EnchantmentHelper.processProjectileSpread(serverLevel, itemStack, livingEntity, 0.0F);
        float i = list.size() == 1 ? 0.0F : 2.0F * h / (list.size() - 1);
        float j = (list.size() - 1) % 2 * i / 2.0F;
        float k = 1.0F;

        for (int l = 0; l < list.size(); l++) {
            ItemStack itemStack2 = list.get(l);
            if (!itemStack2.isEmpty()) {
                float m = j + k * ((l + 1) / 2) * i;
                k = -k;
                int n = l;
                Projectile.spawnProjectile(
                        this.createProjectile(serverLevel, livingEntity, itemStack, itemStack2, bl),
                        serverLevel,
                        itemStack2,
                        projectile -> this.shootProjectile(livingEntity, projectile, n, f, g, m, livingEntity2)
                );
                if (itemStack.isEmpty()) {
                    break;
                }
            }
        }
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity livingEntity, ItemStack itemStack, ItemStack itemStack2, boolean bl) {
        Projectile projectile = super.createProjectile(level, livingEntity, itemStack, itemStack2, bl);
        if (projectile instanceof Arrow arrow) {
            arrow.setBaseDamage(200);
        }
        return projectile;
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i) {
        return isCharged(itemStack);
    }
}
