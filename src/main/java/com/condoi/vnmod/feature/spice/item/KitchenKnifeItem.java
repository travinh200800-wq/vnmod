package com.condoi.vnmod.feature.spice.item;

import com.condoi.vnmod.core.ModRegistry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Vietnamese Kitchen Knife item with real melee damage, attack speed, and durability.
 */
public class KitchenKnifeItem extends Item {
	public KitchenKnifeItem(Properties properties, float attackDamageBonus, float attackSpeed) {
		super(properties.attributes(createKnifeAttributes(attackDamageBonus, attackSpeed - 4.0f)));
	}

	public static ItemAttributeModifiers createKnifeAttributes(float attackDamageBonus, float speedModifier) {
		return ItemAttributeModifiers.builder()
				.add(
						Attributes.ATTACK_DAMAGE,
						new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamageBonus, AttributeModifier.Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND
				)
				.add(
						Attributes.ATTACK_SPEED,
						new AttributeModifier(BASE_ATTACK_SPEED_ID, speedModifier, AttributeModifier.Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND
				)
				.build();
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		ModRegistry.hurtAndBreak(stack, 1, attacker, InteractionHand.MAIN_HAND);
		super.postHurtEnemy(stack, target, attacker);
	}
}
