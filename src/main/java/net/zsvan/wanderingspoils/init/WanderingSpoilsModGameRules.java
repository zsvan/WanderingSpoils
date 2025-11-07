/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.zsvan.wanderingspoils.init;

import net.minecraftforge.fml.common.Mod;

import net.minecraft.world.level.GameRules;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class WanderingSpoilsModGameRules {
	public static final GameRules.Key<GameRules.BooleanValue> DO_WANDERING_TRADER_DROPS = GameRules.register("doWanderingTraderDrops", GameRules.Category.DROPS, GameRules.BooleanValue.create(true));
}