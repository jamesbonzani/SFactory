package com.kingcast25.sfactory.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HoglinRenderer;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;

/** The game's Hoglin, tinted the rust orange of the wrecks. */
public class HogRenderer extends HoglinRenderer {

    public HogRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    protected int getModelTint(HoglinRenderState state) { return 0xFFFFB070; }
}
