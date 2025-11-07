package net.zsvan.wanderingspoils.procedures;

import net.zsvan.wanderingspoils.init.WanderingSpoilsModGameRules;
import net.zsvan.wanderingspoils.WanderingTraderConfig;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

@Mod.EventBusSubscriber
public class WanderingTraderDeathProcedure {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getSource(), event.getEntity());
		}
	}

	public static void execute(LevelAccessor world, DamageSource damagesource, Entity entity) {
		execute(null, world, damagesource, entity);
	}

	private static void execute(@Nullable Event event, LevelAccessor world, DamageSource damagesource, Entity entity) {
		if (damagesource == null || entity == null)
			return;
		String itemId = "";
		boolean isCreativeKill = false;
		boolean shouldDrop = false;
		ItemStack result = ItemStack.EMPTY;
		ItemStack emeralds = ItemStack.EMPTY;
		double droppedCount = 0;
		double emeraldCount = 0;
		double dropAmount = 0;
		double scatter = 0;
		if (world.isClientSide()) {
			return;
		}
		if (!world.getLevelData().getGameRules().getBoolean(WanderingSpoilsModGameRules.DO_WANDERING_TRADER_DROPS)) {
			return;
		}
		if (entity instanceof WanderingTrader) {
			WanderingTrader trader = (WanderingTrader) entity;
			if (damagesource.isCreativePlayer()) {
				isCreativeKill = true;
			}
			MerchantOffers offers = trader.getOffers();
			List<ItemStack> stockItems = new ArrayList<>();
			for (MerchantOffer offer : offers) {
				result = offer.getResult().copy();
				itemId = ForgeRegistries.ITEMS.getKey(result.getItem()).toString();
				if (WanderingTraderConfig.itemBlacklist.contains(itemId)) {
					continue;
				}
				stockItems.add(result);
			}
			Random random = new Random();
			for (ItemStack stockItem : stockItems) {
				shouldDrop = isCreativeKill && WanderingTraderConfig.dropAllOnCreativeKill || random.nextDouble() < WanderingTraderConfig.dropChance;
				if (shouldDrop) {
					dropItem(trader, stockItem, random);
					droppedCount++;
				}
			}
			if (random.nextDouble() < WanderingTraderConfig.dropChance) {
				emeraldCount = 1 + random.nextInt(WanderingTraderConfig.maxEmeraldDrop);
				emeralds = new ItemStack(Items.EMERALD, (int) emeraldCount).copy();
				dropItem(trader, emeralds, random);
				droppedCount++;
			}
		}
	}

	private static void dropItem(WanderingTrader trader, ItemStack stockItem, Random random) {
		double dropAmount = 0;
		double scatter = 0;
		dropAmount = stockItem.getCount();
		if (WanderingTraderConfig.reduceQuantities) {
			dropAmount = Math.min(stockItem.getCount(), WanderingTraderConfig.minDropAmount + random.nextInt(WanderingTraderConfig.maxDropAmount) - (WanderingTraderConfig.minDropAmount + 1));
		}
		ItemStack dropItem = stockItem.copy();
		dropItem.setCount((int) dropAmount);
		ItemEntity itemEntity = new ItemEntity(trader.level(), trader.getX(), trader.getY(), trader.getZ(), dropItem);
		scatter = WanderingTraderConfig.scatterVelocity;
		itemEntity.setDeltaMovement((random.nextDouble() - 0.5) * scatter, 0.2 + random.nextDouble() * 0.1, (random.nextDouble() - 0.5) * scatter);
		trader.level().addFreshEntity(itemEntity);
	}
}