package com.wereworld.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class WerewolfRenderState extends LivingEntityRenderState {
    public boolean isAggressive;
    public boolean isFeralSprint;
    public boolean isCrouching;
    public boolean isEating;
    public float eatTicks;
    public final ItemStackRenderState heldFoodState = new ItemStackRenderState();
    public float attackTime;
    public float hurtProgress;
    public boolean isOnGround = true;
    public float verticalVelocity;
    public int specialAnimId;
    public float specialAnimProgress;
    public boolean isFestive;
}
