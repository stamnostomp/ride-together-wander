package fr.gallonemilien.ridetogether;

/**
 * Implemented by {@code AbstractHorse} (via mixin) so the {@code LivingEntity} travel mixin
 * can read the per-horse "hold still after dismount" timer.
 */
public interface RideTogetherHorse {
    int rideTogether$getHoldTicks();
}
