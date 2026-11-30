package name.modid.mixin;

import name.modid.ItemTeleport;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the player 1 block tall inside Luna Refuge so they can effortlessly
 * mine straight forward through 1x1 tunnels without ducking or getting stuck.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerDimensionsMixin {

    @Unique
    private static final EntityDimensions LUNA_ONE_BLOCK_SIZE = EntityDimensions.changing(0.58f, 0.88f);

    @Unique
    private boolean gregvregs$wasInLuna = false;

    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void gregvregs$oneBlockDimensions(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getWorld() != null && self.getWorld().getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) {
            cir.setReturnValue(LUNA_ONE_BLOCK_SIZE);
        }
    }

    @Inject(method = "getActiveEyeHeight", at = @At("HEAD"), cancellable = true)
    private void gregvregs$oneBlockEyeHeight(EntityPose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getWorld() != null && self.getWorld().getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) {
            cir.setReturnValue(pose == EntityPose.CROUCHING ? 0.62f : 0.74f);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void gregvregs$syncDimensionsOnDimensionChange(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getWorld() == null) return;
        boolean inLuna = self.getWorld().getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY);
        if (inLuna != gregvregs$wasInLuna) {
            gregvregs$wasInLuna = inLuna;
            self.calculateDimensions();
        }
    }
}
