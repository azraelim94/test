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
package org.lightning.digital.game.skillengine.condition;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.skillengine.model.Skill;

/**
 * @author Rolandas
 * @modified Cheatkiller
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ChargeWeaponCondition")
public class ChargeWeaponCondition extends ChargeCondition {

   @Override
   public boolean validate(Skill env) {
	  if (env.getEffector() instanceof Player) {
		 Player effector = (Player) env.getEffector();
		 for (Item item : effector.getEquipment().getEquippedItems()) {
			if (item.getItemTemplate().isWeapon() && item.getConditioningInfo() != null) {
			   if ((item.getEquipmentSlot() & ItemSlot.MAIN_OFF_HAND.getSlotIdMask()) != 0
					   || (item.getEquipmentSlot() & ItemSlot.SUB_OFF_HAND.getSlotIdMask()) != 0) {
				  continue;
			   }
			   item.getConditioningInfo().updateChargePoints(-value);
			}

		 }
	  }
	  return true;
   }
}
