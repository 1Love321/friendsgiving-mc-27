package com.cybersicilian.exile.compat;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import java.util.List;

/**
 * Immersive Portals {@code @Overwrite}s {@code ChunkMap.TrackedEntity.updatePlayer} with an empty body and tracks
 * entities in its own {@code ip_updateEntityTrackingStatus}. Sable's {@code TrackedEntityMixin} (a single redirect of
 * {@code entity.position()} inside {@code updatePlayer}) then cannot apply, and the server crashes the first time an
 * entity is tracked. With both mods loaded, this cancels that one Sable mixin; {@code SableTrackingPortalMixin} does
 * its job inside Immersive Portals' tracker instead.
 */
public final class SableTrackingCanceller implements MixinCanceller {
    private static final String SABLE_TRACKING_MIXIN = "dev.ryanhcode.sable.mixin.entity.entity_tracking.TrackedEntityMixin";

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return SABLE_TRACKING_MIXIN.equals(mixinClassName.replace('/', '.')) && CompatPatch.SABLE_PORTAL_TRACKING.active();
    }
}
