package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.world.Overview;
import java.util.List;
import net.minecraft.network.chat.Component;

/** A building that {@link Overview} shows when it is wired to the power line. */
public interface Monitored {

    Running running();

    /** FE per tick that it uses at most. Negative if it makes power. */
    int mostPower();

    /** What it makes and uses per minute when it never has to wait. What it is there for comes first. */
    List<Overview.Flow> flows();

    Component getDisplayName();
}
