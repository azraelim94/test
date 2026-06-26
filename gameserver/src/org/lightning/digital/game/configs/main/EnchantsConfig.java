/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.configs.main;

import com.aionemu.commons.configuration.Property;

public class EnchantsConfig {

	/**
	 * Supplement Additional Rates
	 */
	@Property(key = "gameserver.supplement.lesser", defaultValue = "1.0")
	public static float LESSER_SUP;
	@Property(key = "gameserver.supplement.regular", defaultValue = "1.0")
	public static float REGULAR_SUP;
	@Property(key = "gameserver.supplement.greater", defaultValue = "1.0")
	public static float GREATER_SUP;
	@Property(key = "gameserver.supplement.mythic", defaultValue = "1.0")
	public static float MYTHIC_SUP;

	/**
	 * ManaStone Rates
	 */
	@Property(key = "gameserver.base.manastone", defaultValue = "50")
	public static float MANA_STONE;
	
	@Property(key = "gameserver.manastone.clean", defaultValue = "false")
	public static boolean CLEAN_STONE;
	
	/*
	 * Skills after sharpening
	 */
	@Property(key = "use.enchant.skills", defaultValue = "true")
	public static boolean USE_ENCHANT_SKILLS;
	
	@Property(key = "gameserver.enchant.time", defaultValue = "5000")
	public static int ENCHANT_TIME;
	
	@Property(key = "gameserver.tampering.time", defaultValue = "5000")
	public static int TEMPERING_TIME;
	
	@Property(key = "use.hard.tampering.formula.for.plume", defaultValue = "true")
	public static boolean USE_HARD_TAMPERING_FORMULA_FOR_PLUME;
	
	@Property(key = "use.retail.stigma.enchant.formula", defaultValue = "true")
	public static boolean USE_RETAIL_STIGMA_ENCHANT_FORMULA;
	
	
	
	@Property(key = "gameserver.always.successful.enchant", defaultValue = "false")
	public static boolean ALWAYS_SUCCESSFUL_ENCHATN;

	@Property(key = "gameserver.enchant.amplified.chance", defaultValue = "40")
	public static short AMPLIFIED_ENCHANT_CHANCE;
	
	@Property(key = "gameserver.tampering.chance", defaultValue = "65")
	public static int TAMPERING_CHANCE;
	
	@Property(key = "gameserver.tampering.plume.chance", defaultValue = "65")
	public static int TAMPERING_PLUME_CHANCE;
	
	@Property(key = "gameserver.stigma.enchant.chance", defaultValue = "50")
	public static int STIGMA_ENCHANT_CHANCE;
	
	/*
	 * The maximum level of sharpening objects magic stones
	 */
	@Property(key = "gameserver.max.amplification.level", defaultValue = "20")
	public static int MAX_AMPLIFICATION_LEVEL;
	
	@Property(key = "gameserver.max.tampering.level", defaultValue = "5")
	public static int MAX_TAMPERING_LEVEL;
	
	@Property(key = "gameserver.max.tampering.plume.level", defaultValue = "15")
	public static int MAX_TAMPERING_PLUME_LEVEL;
	
	@Property(key = "gameserver.max.stigma.level", defaultValue = "8")
	public static int MAX_STIGMA_LEVEL;
	
	@Property(key = "gameserver.stigma.enchant.disabled", defaultValue = "false")
	public static boolean ENCHANT_STIGMA_DISABLED;
}
