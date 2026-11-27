package com.wereworld.registry;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ModWoodTypes {
    public static final BlockSetType DARK_PINE_SET_TYPE = BlockSetType.register(new BlockSetType("wereworld:dark_pine"));
    public static final WoodType DARK_PINE = WoodType.register(new WoodType("wereworld:dark_pine", DARK_PINE_SET_TYPE));
}
