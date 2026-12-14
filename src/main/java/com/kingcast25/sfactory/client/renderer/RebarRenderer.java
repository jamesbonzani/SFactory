package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.Rebar;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Draws a rod like an arrow, with the texture named after its item. */
public class RebarRenderer extends ArrowRenderer<Rebar, RebarRenderer.State> {

    public static class State extends ArrowRenderState {
        Identifier texture;
    }

    public RebarRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(Rebar rebar, State state, float partialTicks) {
        super.extractRenderState(rebar, state, partialTicks);
        String name = rebar.item().isEmpty() ? "iron_rod" : BuiltInRegistries.ITEM.getKey(rebar.item().getItem()).getPath();
        state.texture = Identifier.fromNamespaceAndPath(SFactory.MODID, "textures/entity/rebar/" + name + ".png");
    }

    @Override
    protected Identifier getTextureLocation(State state) { return state.texture; }
}
