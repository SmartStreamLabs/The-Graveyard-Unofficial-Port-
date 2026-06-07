package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.entities.CorruptedIllager;
import net.minecraft.client.renderer.entity.state.UndeadRenderState;

public class CorruptedIllagerRenderState extends UndeadRenderState {
    public CorruptedIllager.State state = CorruptedIllager.State.CROSSED;
    public boolean modelDamaged;
    public boolean aggressive;
}
