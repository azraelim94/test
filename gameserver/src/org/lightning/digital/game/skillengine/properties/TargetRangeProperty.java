/*
 * This file is part of aion-unique <aion-unique.com>.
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

import java.util.List;

import org.apache.commons.lang3.Range;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.Trap;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PositionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public class TargetRangeProperty {

	private static final Logger log = LoggerFactory.getLogger(TargetRangeProperty.class);

	/**
	 * @param skill
	 * @param properties
	 * @return
	 */
	public static final boolean set(final Skill skill, Properties properties) {

		TargetRangeAttribute value = properties.getTargetType();
		int distanceToTarget = properties.getTargetDistance();
		int maxcount = properties.getTargetMaxCount();
		int effectiveRange = skill.getEffector() instanceof Trap ? ((Trap) skill.getEffector()).getGameStats().getEffectiveRange(): properties.getEffectiveRange();
		int altitude = properties.getEffectiveAltitude() != 0 ? properties.getEffectiveAltitude() : 1;

		final List<Creature> effectedList = skill.getEffectedList();
		skill.setTargetRangeAttribute(value);
		
		switch (value) {
			case ONLYONE:
				break;
			case AREA:
				final Creature firstTarget = skill.getFirstTarget();

				if (firstTarget == null) {
					log.warn("CHECKPOINT: first target is null for skillid " + skill.getSkillTemplate().getSkillId());
					return false;
				}
				
				// Create a sorted map of the objects in knownlist
				// and filter them properly
				for (VisibleObject nextCreature : firstTarget.getKnownList().getKnownObjects().values()) {
					if (!(nextCreature instanceof Creature))
						continue;
					if (((Creature) nextCreature).getLifeStats() == null)
						continue;
					if (((Creature) nextCreature).getLifeStats().isAlreadyDead())
						continue;
					
					//if (nextCreature instanceof Kisk && isInsideDisablePvpZone((Creature) nextCreature))
					//	continue;
	
					if (Math.abs(firstTarget.getZ() - nextCreature.getZ()) > altitude
						|| ((nextCreature instanceof Player) && ((Player) nextCreature).isInPlayerMode(PlayerMode.WINDSTREAM))) {
						continue;
					}
					

					// TODO this is a temporary hack for traps
					if (skill.getEffector() instanceof Trap && ((Trap) skill.getEffector()).getCreator() == nextCreature)
						continue;

					// Players in blinking state must not be counted
					if (skill.getSkillTemplate().getProperties().getTargetRelation() == TargetRelationAttribute.ENEMY && (nextCreature instanceof Player) && (((Player) nextCreature).isProtectionActive()))
						continue;

					if (skill.isPointSkill()) {
						if (MathUtil.isIn3dRange(skill.getX(), skill.getY(), skill.getZ(), nextCreature.getX(),
							nextCreature.getY(), nextCreature.getZ(), effectiveRange)) {
							skill.getEffectedList().add((Creature) nextCreature);
						}
					}
					else if (properties.getEffectiveAngle() > 0) {
						// Fire Storm; only positive angles
						float angle = properties.getEffectiveAngle() / 2f;
						Range<Float> range = Range.between(angle, -angle);
						float angleToTarget = PositionUtil.getAngleToTarget(skill.getEffector(), nextCreature);
						angleToTarget = angleToTarget >= 180 ? angleToTarget - 360 : angleToTarget;
						if (properties.getDirection() != AreaDirections.BACK) {
							if (!range.contains(angleToTarget))
								continue;
						}
						else {
							if (range.contains(PositionUtil.getAngleToTarget(skill.getEffector(), nextCreature)))
								continue;
						}
						if (!MathUtil.isInRange(skill.getEffector(), nextCreature, properties.getEffectiveDist() + 1f))
							continue;
						if (nextCreature == skill.getEffector()) {
							continue;
						}
						skill.getEffectedList().add((Creature) nextCreature);
					}
					else if (properties.getEffectiveDist() > 0) {
						// Lightning bolt
						if (MathUtil.isInsideAttackCylinder(skill.getEffector(), nextCreature, properties.getEffectiveDist() + 2, effectiveRange + 2,
								properties.getDirection()) || MathUtil.isIn3dRange(firstTarget, nextCreature, effectiveRange
									+ firstTarget.getObjectTemplate().getBoundRadius().getCollision())) {
							if (!skill.shouldAffectTarget(nextCreature))
								continue;
							skill.getEffectedList().add((Creature) nextCreature);
						}
					}
					else if (MathUtil.isIn3dRange(firstTarget, nextCreature, effectiveRange
						+ firstTarget.getObjectTemplate().getBoundRadius().getCollision())) {
						if (!skill.shouldAffectTarget(nextCreature))
							continue;
						skill.getEffectedList().add((Creature) nextCreature);
					}
				}

				break;
			case PARTY:
				// fix for Bodyguard(417)
				if (maxcount == 1)
					break;
				int partyCount = 0;
				if (skill.getEffector() instanceof Player) {
					Player effector = (Player) skill.getEffector();
					// TODO merge groups ?
					if (effector.isInAlliance2()) {
						effectedList.clear();
						for (Player player : effector.getPlayerAllianceGroup2().getMembers()) {
							if (partyCount >= 6 || maxcount > 0 && partyCount >= maxcount)
								break;
							if (!player.isOnline())
								continue;
							if (MathUtil.isIn3dRange(effector, player, effectiveRange + 1)) {
								effectedList.add(player);
								partyCount++;
							}
						}
					}
					else if (effector.isInGroup2()) {
						effectedList.clear();
						for (Player member : effector.getPlayerGroup2().getMembers()) {
							if (maxcount > 0 && partyCount >= maxcount)
								break;
							// TODO: here value +4 till better move controller developed
							if (member != null && MathUtil.isIn3dRange(effector, member, effectiveRange + 1)) {
								effectedList.add(member);
								partyCount++;
							}
						}
					}
				}
				break;
			case PARTY_WITHPET:
				if (skill.getEffector() instanceof Player) {
					final Player effector = (Player) skill.getEffector();
					effectedList.clear();
					
					if (effector.isInTeam()) {
						for (Player player : effector.getCurrentTeam().getOnlineMembers()) {
							if (player.getLifeStats().isAlreadyDead())
								continue;
							if (MathUtil.isIn3dRange(effector, player, effectiveRange + 1)) {
								effectedList.add(player);
								Summon aMemberSummon = player.getSummon();
								if (aMemberSummon != null)
									effectedList.add(aMemberSummon);
							}
						}
					}
					else if (effector.getSummon() != null) {
						Summon aMemberSummon = effector.getSummon();
						effectedList.add(effector);
						effectedList.add(aMemberSummon);
					}
					else {
						effectedList.add(effector);
					}
				}
				break;
			case POINT:
				for (VisibleObject nextCreature : skill.getEffector().getKnownList().getKnownObjects().values()) {
					if (!(nextCreature instanceof Creature))
						continue;
					if (((Creature) nextCreature).getLifeStats().isAlreadyDead())
						continue;

					if (nextCreature instanceof Trap && !((Trap)nextCreature).getMaster().isEnemy(skill.getEffector())) {
						continue;
					}

					// Players in blinking state must not be counted
					if (skill.getSkillTemplate().getProperties().getTargetRelation() == TargetRelationAttribute.ENEMY && (nextCreature instanceof Player) && (((Player) nextCreature).isProtectionActive()))
						continue;

					if (MathUtil.getDistance(skill.getX(), skill.getY(), skill.getZ(), nextCreature.getX(), nextCreature.getY(),
											 nextCreature.getZ()) <= distanceToTarget + 1) {
						effectedList.add((Creature) nextCreature);
					}
				}
			case NONE:
				break;

		// TODO other enum values
		}
		return true;
	}
	
	@SuppressWarnings("unused")
	private static final boolean isInsideDisablePvpZone(Creature creature) {
		for (ZoneInstance zone : creature.getPosition().getMapRegion().getZones(creature)) {
			if (creature.isInsideZoneType(ZoneType.PVP) && zone.getZoneTemplate().getFlags() == 0)
				return true;
		}
		return false;
	}
}
