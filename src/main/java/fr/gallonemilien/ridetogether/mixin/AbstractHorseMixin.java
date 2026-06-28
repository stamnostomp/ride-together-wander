package fr.gallonemilien.ridetogether.mixin;

import fr.gallonemilien.ridetogether.RideTogetherConfig;
import fr.gallonemilien.ridetogether.RideTogetherHorse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin implements RideTogetherHorse {
    @Shadow
    protected abstract void doPlayerRide(Player player);

    @Unique
    private int rideTogether$holdTicks = 0;

    @Unique
    private boolean rideTogether$wasVehicle = false;

    @Override
    public int rideTogether$getHoldTicks() {
        return this.rideTogether$holdTicks;
    }

    /**
     * Starts the "hold still" timer the moment a rider dismounts, then counts it down.
     * While the timer is running, {@code LivingEntityMixin#travel} keeps the horse in place;
     * once it expires the horse is free to wander again.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void rideTogether$tickHoldTimer(CallbackInfo ci) {
        final AbstractHorse horse = (AbstractHorse) (Object) this;
        final boolean isVehicle = horse.isVehicle();

        if (this.rideTogether$wasVehicle && !isVehicle
                && RideTogetherConfig.get().holdStillAfterDismount) {
            this.rideTogether$holdTicks = RideTogetherConfig.get().holdStillTicks();
        }
        this.rideTogether$wasVehicle = isVehicle;

        if (this.rideTogether$holdTicks > 0) {
            this.rideTogether$holdTicks--;
        }
    }

    @Inject(method ="mobInteract", at=@At("HEAD"), cancellable = true)
    private void mobInteract(Player player, InteractionHand interactionHand, CallbackInfoReturnable<InteractionResult> cir) {
        final AbstractHorse horse = (AbstractHorse)(Object) this;
        /* Instant tame the horse in creative mode */
        if(!horse.isTamed() && player.isCreative()) {
            horse.tameWithName(player);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }

        /* Make the second player ride the horse */
        if(horse.isVehicle()) {
            doPlayerRide(player);
            player.startRiding(horse, true, true);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
