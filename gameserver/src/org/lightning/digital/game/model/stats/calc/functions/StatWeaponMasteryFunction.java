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
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;


/**
 * @author ATracer (based on Mr.Poke WeaponMasteryModifier)
 */
public class StatWeaponMasteryFunction extends StatRateFunction {

	private final ItemGroup itemGroup;

	public StatWeaponMasteryFunction(ItemGroup itemGroup, StatEnum name, int value, boolean bonus) {
		super(name, value, bonus);
		this.itemGroup = itemGroup;
	}

	@Override
	public void apply(Stat2 stat) {
		Player player = (Player) stat.getOwner();
		ItemGroup mainWeapon = player.getEquipment().getMainHandWeaponType();
		ItemGroup offHandWeapon = player.getEquipment().getOffHandWeaponType();
		switch (this.stat) {
			case MAIN_HAND_POWER:
				if (mainWeapon != null && mainWeapon.equals(itemGroup))
					super.apply(stat);
				break;
			case OFF_HAND_POWER:
				if (offHandWeapon != null && offHandWeapon.equals(itemGroup))
					super.apply(stat);
				break;
			default:
				if (mainWeapon != null && mainWeapon.equals(itemGroup))
					super.apply(stat);
		}
	}

}
