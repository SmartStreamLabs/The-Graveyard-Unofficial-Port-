package com.finallion.graveyard.fabric.blockentity;

import net.minecraft.util.Mth;

final class SarcophagusLidAnimator {
    private boolean shouldBeOpen;
    private float openness;
    private float oldOpenness;

    void tickLid() {
        oldOpenness = openness;
        if (!shouldBeOpen && openness > 0.0F) {
            openness = Math.max(openness - 0.1F, 0.0F);
        } else if (shouldBeOpen && openness < 1.0F) {
            openness = Math.min(openness + 0.1F, 1.0F);
        }
    }

    float getOpenness(float tickDelta) {
        return Mth.lerp(tickDelta, oldOpenness, openness);
    }

    void shouldBeOpen(boolean open) {
        shouldBeOpen = open;
    }
}
