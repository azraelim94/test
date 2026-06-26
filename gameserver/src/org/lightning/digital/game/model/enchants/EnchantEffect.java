/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.enchants;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatAddFunction;
import org.lightning.digital.game.model.stats.container.StatEnum;

/**
 *
 * @author xTz
 */
public class EnchantEffect implements StatOwner {

	private List<IStatFunction> functions = new ArrayList<>();

	public EnchantEffect(Item item, Player player, List<EnchantStat> enchantStats) {
		Long itemSlot = item.getEquipmentSlot();
		if (enchantStats == null)
			return;
		for (EnchantStat enchantStat : enchantStats) {
			switch(enchantStat.getStat()) {
				case PHYSICAL_ATTACK:
					StatEnum stat = null;
					if (item.getItemTemplate().isArmor() || itemSlot == ItemSlot.MAIN_OR_SUB.getSlotIdMask())
						stat = StatEnum.PHYSICAL_ATTACK;
					else if (itemSlot == ItemSlot.MAIN_HAND.getSlotIdMask())
						stat = StatEnum.MAIN_HAND_POWER;
					else
						stat = StatEnum.OFF_HAND_POWER;
					functions.add(new StatAddFunction(stat, enchantStat.getValue(), false));
					break;
				case MAGICAL_ATTACK:
					if (item.getItemTemplate().isArmor() || itemSlot == ItemSlot.MAIN_OR_SUB.getSlotIdMask())
						stat = StatEnum.MAGICAL_ATTACK;
					else if (itemSlot == ItemSlot.MAIN_HAND.getSlotIdMask())
						stat = StatEnum.MAIN_HAND_POWER;
					else
						stat = StatEnum.OFF_HAND_POWER;
					functions.add(new StatAddFunction(stat, enchantStat.getValue(), false));
					break;
				case BOOST_MAGICAL_SKILL:
					if (item.getItemTemplate().isArmor() || itemSlot == ItemSlot.MAIN_HAND.getSlotIdMask() || itemSlot == ItemSlot.MAIN_OR_SUB.getSlotIdMask())
						functions.add(new StatAddFunction(enchantStat.getStat(), enchantStat.getValue(), false));
					break;
				default :
					functions.add(new StatAddFunction(enchantStat.getStat(), enchantStat.getValue(), false));
					break;
			}
		}
		player.getGameStats().addEffect(EnchantEffect.this, functions);
	}

	public void endEffect(Player player) {
		functions.clear();
		player.getGameStats().endEffect(this);
	}

}
