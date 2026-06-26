/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.stats.calc.functions;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.item.enums.ItemSubType;

/**
 * @author WeRn
 */
public class StatArmorMasteryFunction extends StatRateFunction {

	private final ItemSubType subGroup;

	public StatArmorMasteryFunction(ItemSubType subGroup, StatEnum name, int value, boolean bonus) {
		super(name, value, bonus);
		this.subGroup = subGroup;
	}
	
	@Override
	public void apply(Stat2 stat) {
		Player player = (Player) stat.getOwner();
		if (subGroup == null || subGroup.getArmorType() == null)
			return;
		
//		System.out.println(name + " StatArmorMasteryFunction-name");
//		System.out.println(value + " StatArmorMasteryFunction-value");
//		System.out.println(bonus + " StatArmorMasteryFunction-bonus");
//		System.out.println(subGroup + " StatArmorMasteryFunction-subGroup");
//		System.out.println(subGroup.getArmorType() + " StatArmorMasteryFunction-getArmorType");
		
		if (player.getEquipment().isArmorEquipped(subGroup)) {
//			System.out.println(subGroup + " StatArmorMasteryFunction");
			super.apply(stat);
		}
	}
}