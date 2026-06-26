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
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.LeftHandSlot;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Cheatkiller
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LeftHandCondition")
public class LeftHandCondition extends Condition {
	
	@XmlAttribute(name = "type")
	private LeftHandSlot type;


	@Override
	public boolean validate(Skill env) {
		if (env.getEffector() instanceof Player) {
			Player player = (Player) env.getEffector();
			switch (type) {
				case DUAL: {
					if ((player.getEquipment().getOffHandWeapon() != null && !player.getEquipment().getOffHandWeapon().getItemTemplate().isTwoHandWeapon())
							|| (player.getEquipment().getMainHandWeapon() != null && player.getEquipment().getMainHandWeapon().getItemTemplate().isTwoHandWeapon() && env.getSkillTemplate().getWeaponCondition().isValidWeapon(player.getEquipment().getMainHandWeapon().getItemTemplate().getItemGroup())))
						return true;
					else {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_SKILL_NEED_DUAL_WEAPON);
						return false;
					}
				}
				case SHIELD: {
					if (player.getEquipment().isShieldEquipped())
						return true;
					else {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_SKILL_NEED_SHIELD);
						return false;
					}
				}
			}
		}
		return false;
	}
	
	public boolean validate(Effect effect) {
		if (effect.getEffector() instanceof Player) {
			Player player = (Player) effect.getEffector();

			switch (type) {
				case DUAL: {
					if (effect.getTargetSlotEnum() == SkillTargetSlot.NOSHOW) {
						return true;
					}
					if ((player.getEquipment().getOffHandWeapon() != null && !player.getEquipment().getMainHandWeapon().getItemTemplate().isTwoHandWeapon())
							|| (player.getEquipment().getMainHandWeapon() != null && player.getEquipment().getMainHandWeapon().getItemTemplate().isTwoHandWeapon() && effect.getSkillTemplate().getWeaponCondition().isValidWeapon(player.getEquipment().getMainHandWeapon().getItemTemplate().getItemGroup())))
						return true;
					else {
						return false;
					}
				}
				case SHIELD: {
					if (player.getEquipment().isShieldEquipped())
						return true;
					else {
						return false;
					}
				}
			}
		}
		return false;
	}
}