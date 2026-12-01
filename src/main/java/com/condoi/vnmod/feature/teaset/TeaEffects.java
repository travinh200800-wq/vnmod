package com.condoi.vnmod.feature.teaset;

import com.condoi.vnmod.core.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Shared tea & beverage drinking & brewing feedback effects.
 * Drinking Vietnamese green tea, iced tea, or sweet iced tea refreshes the player and clears tobacco dizziness.
 */
public final class TeaEffects {
	private TeaEffects() {
	}

	public static void drinkCup(Level level, Player player) {
		player.getFoodData().eat(2, 0.6f);
		player.removeEffect(ModRegistry.nauseaEffect());
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
		playDrinkSound(level, player);
	}

	public static void drinkFilteredWater(Level level, Player player) {
		player.getFoodData().eat(1, 0.25f);
		player.clearFire();
		playDrinkSound(level, player);
	}

	public static void drinkIcedTea(Level level, Player player, boolean hasIce) {
		player.getFoodData().eat(2, 0.5f);
		player.removeEffect(ModRegistry.nauseaEffect());
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, hasIce ? 500 : 300, 0));
		player.addEffect(new MobEffectInstance(MobEffects.HASTE, hasIce ? 400 : 200, 0));
		playDrinkSound(level, player);
	}

	public static void drinkSweetTea(Level level, Player player, boolean hasIce) {
		player.getFoodData().eat(3, 0.6f);
		player.removeEffect(ModRegistry.nauseaEffect());
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, hasIce ? 700 : 450, 0));
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
		playDrinkSound(level, player);
	}

	private static void playDrinkSound(Level level, Player player) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 0.8f, 1.0f + level.getRandom().nextFloat() * 0.15f);
	}

	public static void emitBrewSteam(ServerLevel level, Vec3 pos) {
		level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y, pos.z, 6, 0.12, 0.08, 0.12, 0.01);
	}
}
