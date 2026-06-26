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
package org.lightning.digital.game.skillengine.properties;

import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.properties.Properties.CastState;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer
 */
public class FirstTargetRangeProperty {

	/**
	 * @param skill
	 * @param properties
	 */
	public static boolean set(Skill skill, Properties properties, CastState castState) {
		float firstTargetRange = properties.getFirstTargetRange();
		if (!skill.isFirstTargetRangeCheck())
			return true;

		Creature effector = skill.getEffector();
		Creature firstTarget = skill.getFirstTarget();

		if (firstTarget == null)
			return false;

		if (firstTarget.getObjectId() == effector.getObjectId()) {
			return true;
		}

		if (!castState.isCastStart() && !(effector instanceof Player)) { //NPCs don't cancel skills after once started, could be abused -> no range or geo to check
		   return true;
		}
			
		//on end cast check add revision distance value
		if(!castState.isCastStart())
			firstTargetRange += properties.getRevisionDistance();
		
		// Add Weapon Range to distance
		if (properties.isAddWeaponRange()) {
			firstTargetRange += (float) skill.getEffector().getGameStats().getAttackRange().getCurrent() / 1000f;
		}
		
		boolean isInAttackRange = MathUtil.isInAttackRange(effector, firstTarget, firstTargetRange);
		if(!isInAttackRange && !firstTarget.getEffectController().isInAnyAbnormalState(AbnormalState.CANT_MOVE_STATE)) {
			if(effector instanceof Player) {
				if(skill.getSkillTemplate().getDuration() > 0 || properties.getFirstTargetRange() == 0) {
					PacketSendUtility.sendPacket((Player) effector, SM_SYSTEM_MESSAGE.STR_ATTACK_TOO_FAR_FROM_TARGET);
					return false;
				}
			}
			else {
				return false;
			}
		}

		// TODO check for all targets too
		// Summon Group Member exception
		if (skill.getSkillTemplate().getSkillId() != 1606 && effector.getTransformModel().getModelId() != 284867) {
			if (!GeoEngine.getInstance().canSee(effector, firstTarget)) {
				if (effector instanceof Player) {
					PacketSendUtility.sendPacket((Player) effector, SM_SYSTEM_MESSAGE.STR_SKILL_OBSTACLE);
				}
				return false;
			}
		}
		return true;
	}

}
