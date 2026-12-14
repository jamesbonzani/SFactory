package com.kingcast25.sfactory.block.entity;

import org.jetbrains.annotations.Nullable;

/** One end of a link. It runs on the server only. */
public interface LinkEnd {

    void tick();

    /** Why nothing gets to the other end although there is one, or null. */
    @Nullable String problem();
}
