package com.kingcast25.sfactory.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** A screen without slots. As those with slots do, it closes with the inventory key too. */
public abstract class PanelScreen extends Screen {

    protected PanelScreen(Component title) { super(title); }

    /** Whether the player is writing a text that can have the letter of that key. */
    protected boolean isWriting() { return false; }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (isWriting() || !minecraft.options.keyInventory.matches(event)) return super.keyPressed(event);
        onClose();
        return true;
    }
}
