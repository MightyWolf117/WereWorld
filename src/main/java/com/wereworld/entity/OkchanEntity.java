package com.wereworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.wereworld.rpg.ProgressionManager;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Okchan, el Alfa Verdadero:
 * Líder de la Nación de los Lobos. Viste esmoquin con adornos de armadura.
 * Ofrece lore sobre los licántropos salvajes y asigna misiones de cacería, combate y recolección.
 */
public class OkchanEntity extends PathfinderMob implements GeoEntity {

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.werewolf.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.werewolf.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.werewolf.attack");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public OkchanEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 120;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createOkchanAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        var pd = sp.getPersistentData();
        int karma = pd.getIntOr("wereworld_karma", 0);
        var curFaction = com.wereworld.faction.FactionManager.getFaction(sp);
        if (karma < 0 || curFaction == com.wereworld.faction.FactionType.HUNTERS
                || curFaction == com.wereworld.faction.FactionType.WILD_WEREWOLVES) {
            sp.sendSystemMessage(Component.literal("§c[Okchan, el Alfa Verdadero] §7Tu senda actual es enemiga de nuestra Nación. Mis guardias vigilan cada paso tuyo."));
            return InteractionResult.SUCCESS;
        }
        if (curFaction == com.wereworld.faction.FactionType.NONE) {
            com.wereworld.faction.FactionManager.joinFaction(sp, com.wereworld.faction.FactionType.TRUE_WEREWOLVES);
        }

        // Misión secundaria de facción (Entrega de Recursos con Emboscada de Cazadores)
        if (!com.wereworld.faction.FactionType.TRUE_WEREWOLVES.id.equals(pd.getStringOr(com.wereworld.faction.FactionQuestManager.KEY_QUEST_FACTION, ""))) {
            com.wereworld.faction.FactionQuestManager.assignTrueWerewolfDeliveryQuest(sp);
        } else {
            com.wereworld.faction.FactionQuestManager.tryCompleteWolfDeliveryQuest(sp);
        }

        // Diálogo inicial de Lore
        if (!pd.getBooleanOr("wereworld_okchan_met", false)) {
            pd.putBoolean("wereworld_okchan_met", true);
            sp.sendSystemMessage(Component.literal("§6[Okchan, el Alfa Verdadero] §f\"Los licántropos salvajes son almas que perdieron la cabeza por la maldición.\""));
            sp.sendSystemMessage(Component.literal("§6[Okchan] §f\"Tú mismo eres una amenaza al haber sido convertido de forma salvaje... pero si demuestras honor, te enseñaré a desatar tu verdadero potencial.\""));
            assignMission(sp, 0);
            return InteractionResult.SUCCESS;
        }

        int mType = pd.getIntOr("wereworld_okchan_mission_type", -1);
        int prog = pd.getIntOr("wereworld_okchan_mission_prog", 0);
        int goal = pd.getIntOr("wereworld_okchan_mission_goal", 1);

        if (mType < 0) {
            assignMission(sp, 0);
            return InteractionResult.SUCCESS;
        }

        // Misión 2 = Recolección (12 Lingotes de Plata + 8 Wolfsbane)
        if (mType == 2) {
            int silverCount = countItem(sp, ModItems.SILVER_INGOT.get());
            int wolfsbaneCount = countItem(sp, ModBlocks.WOLFSBANE.get().asItem());
            if (silverCount >= 12 && wolfsbaneCount >= 8) {
                consumeItem(sp, ModItems.SILVER_INGOT.get(), 12);
                consumeItem(sp, ModBlocks.WOLFSBANE.get().asItem(), 8);
                prog = goal;
            }
        }

        if (prog >= goal) {
            sp.getInventory().add(new ItemStack(ModItems.WOLFITE_INGOT.get(), 2));
            ProgressionManager.grantProgressionXp(sp, 450);
            com.wereworld.faction.FactionManager.addReputation(sp, 50);
            com.wereworld.lycanthropy.LycanthropyManager.setKarma(sp, karma + 5);
            sp.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 0.9F);
            sp.sendSystemMessage(Component.literal("§a[Okchan, el Alfa Verdadero] §f\"Bien hecho. Tu control crece y tu verdadero potencial despierta.\" §b(+450 XP, +5 Karma, 2 Wolfita)"));
            assignMission(sp, (mType + 1) % 3);
        } else {
            String desc = switch (mType) {
                case 0 -> "Cacería: Elimina Licántropos Salvajes (" + prog + "/" + goal + ")";
                case 1 -> "Combate: Derrota a un Alfa Salvaje (" + prog + "/" + goal + ")";
                default -> "Recolección: Tráeme 12 Lingotes de Plata y 8 Wolfsbane";
            };
            sp.sendSystemMessage(Component.literal("§6[Okchan] §fPrueba actual: §e" + desc));
        }
        return InteractionResult.SUCCESS;
    }

    private static void assignMission(ServerPlayer sp, int type) {
        int goal = switch (type) {
            case 0 -> 6;
            case 1 -> 1;
            default -> 1;
        };
        var pd = sp.getPersistentData();
        pd.putInt("wereworld_okchan_mission_type", type);
        pd.putInt("wereworld_okchan_mission_prog", 0);
        pd.putInt("wereworld_okchan_mission_goal", goal);
        String msg = switch (type) {
            case 0 -> "Cacería: Elimina 6 Licántropos Salvajes para proteger el equilibrio.";
            case 1 -> "Combate: Derrota a 1 Alfa Salvaje en duelo.";
            default -> "Recolección: Reúne 12 Lingotes de Plata y 8 Wolfsbane para nuestros altares lunares.";
        };
        sp.sendSystemMessage(Component.literal("§b[Okchan, el Alfa Verdadero] §fNueva prueba: §e" + msg));
    }

    private static int countItem(ServerPlayer sp, Item item) {
        int total = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(item)) total += st.getCount();
        }
        return total;
    }

    private static void consumeItem(ServerPlayer sp, Item item, int amount) {
        int rem = amount;
        for (int i = 0; i < sp.getInventory().getContainerSize() && rem > 0; i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(item)) {
                int take = Math.min(rem, st.getCount());
                st.shrink(take);
                rem -= take;
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(new AnimationController<>("attack", 2, state -> {
            if (this.getSwingAnimation(0.0F) > 0.0F) {
                return state.setAndContinue(ANIM_ATTACK);
            }
            state.controller().reset();
            return PlayState.STOP;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
