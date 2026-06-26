/*
 * This file is part of aion-unique <aion-unique.com>.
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
package org.lightning.digital.game.skillengine.properties;

import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Servant;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.skillengine.model.Skill;

/**
 * @author ATracer
 */
public class TargetRelationProperty {

	/**
	 * @param skill
	 * @param properties
	 * @return
	 */
	public static boolean set(final Skill skill, Properties properties) {

		TargetRelationAttribute value = properties.getTargetRelation();

		final List<Creature> targetsList = skill.getEffectedList();
		boolean isMaterialSkill = DataManager.MATERIAL_DATA.isMaterialSkill(skill.getSkillId());
		Creature source = skill.getEffector();

		switch (value) {
			case ALL:
				break;
			case ENEMY:
				for (Iterator<Creature> iter = targetsList.iterator(); iter.hasNext();) {
					Creature target = iter.next();

					if (target instanceof Summon) {
						Summon summon = (Summon) target;
						if (summon.isEnemy(source) && summon.getMaster().isEnemy(source)) {
							continue;
						}
					}
					else if (source.isEnemy(target) || isMaterialSkill)
						continue;

					iter.remove();
				}
				break;
			case FRIEND:
				for (Iterator<Creature> iter = targetsList.iterator(); iter.hasNext();) {
					Creature target = iter.next();

					if (!source.isEnemy(target) && isBuffAllowed(source, target) || isMaterialSkill)
						continue;

					iter.remove();
				}

				if (targetsList.isEmpty()) {
					skill.setFirstTarget(skill.getEffector());
					targetsList.add(skill.getEffector());
				}
				else {
					skill.setFirstTarget(targetsList.get(0));
				}
				break;
			case MYPARTY:
				for (Iterator<Creature> iter = targetsList.iterator(); iter.hasNext();) {
					Creature target = iter.next();

					if (target instanceof Player) {
						Player targetPlayer = (Player) target;
						if (isBuffAllowed(source, targetPlayer)) {
							Player sourcePlayer;
							if (source instanceof Servant) {
								sourcePlayer = (Player) ((Servant) source).getMaster();
							}
							else {
								sourcePlayer = (Player) source;
							}

							if (sourcePlayer.isInAlliance2() && targetPlayer.isInAlliance2()) {
								if (!sourcePlayer.isEnemy(targetPlayer)
										&& sourcePlayer.getPlayerAlliance2().getObjectId().equals(targetPlayer.getPlayerAlliance2().getObjectId())) {
									continue;
								}
							}
							else if (sourcePlayer.isInGroup2() && targetPlayer.isInGroup2()) {
								if (!sourcePlayer.isEnemy(targetPlayer)
										&& sourcePlayer.getPlayerGroup2().getTeamId().equals(targetPlayer.getPlayerGroup2().getTeamId())) {
									continue;
								}
							}
							else if (targetPlayer.equals(sourcePlayer)) {
								continue;
							}
						}
					}
					iter.remove();
				}

				if (!targetsList.isEmpty()) {
					skill.setFirstTarget(targetsList.get(0));
				}
				break;
		}

		return true;
	}

	/**
	 * @param source
	 * @param target
	 * @return true = allow buff, false = deny buff
	 */
	public static boolean isBuffAllowed(Creature source, Creature target) {
		if (source == null || target == null) {
			return false;
		}

		if (target instanceof SiegeNpc) {
			switch (((SiegeNpc) target).getObjectTemplate().getAbyssNpcType()) {
				case ARTIFACT:
				case ARTIFACT_EFFECT_CORE:
				case DOOR:
				case DOORREPAIR:
					return false;
			}
		}

		return isSameAreaType(source, target);
	}

	public static boolean isSameAreaType(Creature source, Creature target) {
		return source.isInsidePvPZone() == target.isInsidePvPZone();
	}

}