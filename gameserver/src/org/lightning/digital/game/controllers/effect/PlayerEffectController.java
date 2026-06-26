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
package org.lightning.digital.game.controllers.effect;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Queue;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.common.legacy.GroupEvent;
import org.lightning.digital.game.model.team2.common.legacy.PlayerAllianceEvent;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABNORMAL_STATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_TRANSFORM;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer
 */
public class PlayerEffectController extends EffectController {
	
	private Queue<Integer> activeTraps = new LinkedList<Integer>();

	public PlayerEffectController(Creature owner) {
		super(owner);
	}
	
	@Override
	public void addEffect(Effect effect) {
		if (checkDuelCondition(effect) && !effect.getIsForcedEffect())
			return;
		super.addEffect(effect);
		updatePlayerIconsAndGroup(effect, true);
		if (effect.isStumbleEffect()) {
			getOwner().getController().cancelCurrentSkill();
		}
	}

	@Override
	public void clearEffect(Effect effect, boolean broadcast) {
		super.clearEffect(effect, broadcast);
		updatePlayerIconsAndGroup(effect, broadcast);
	}

	@Override
	public Player getOwner() {
		return (Player) super.getOwner();
	}

	/**
	 * @param effect
	 */
	private void updatePlayerIconsAndGroup(Effect effect, boolean broadcast) {
		if (!effect.isPassive() && broadcast) {
			updatePlayerEffectIcons(effect);
			if (getOwner().isInTeam()) {
				if (effect.getTargetSlotEnum().getId() == 8) {
					return;
				}
				if (getOwner().isInGroup2()) {
					PlayerGroupService.updateGroup(getOwner(), GroupEvent.MOVEMENT);
					PlayerGroupService.updateGroupEffects(getOwner(), effect.getTargetSlotEnum().getId());
					PlayerGroupService.updateGroup(getOwner(), GroupEvent.MOVEMENT);
				}
				else if (getOwner().isInAlliance2()) {
					PlayerAllianceService.updateAlliance(getOwner(), PlayerAllianceEvent.MOVEMENT);
					PlayerAllianceService.updateAlliance(getOwner(), PlayerAllianceEvent.MOVEMENT);
					PlayerAllianceService.updateAllianceEffects(getOwner(), effect.getTargetSlotEnum().getId());
					PlayerAllianceService.updateAlliance(getOwner(), PlayerAllianceEvent.MOVEMENT);
				}
			}
		}
	}
	
	@Override
	public void updatePlayerEffectIcons(Effect effect) {
		if (effect == null) {
			if (getOwner().isTransformed()) //send sm_transform if player is transformed
				PacketSendUtility.sendPacket(getOwner(), new SM_TRANSFORM(getOwner()));
		}
		int slot = effect != null ? effect.getTargetSlotEnum().getId() : SkillTargetSlot.FULLSLOTS;
		Collection<Effect> effects = getAbnormalEffectsToShow();
		
		PacketSendUtility.sendPacket((Player) getOwner(), new SM_ABNORMAL_STATE(getOwner(), effects, abnormals, slot));
	}
	
	/**
	 * Effect of DEBUFF should not be added if duel ended (friendly unit)
	 * 
	 * @param effect
	 * @return
	 */
	private boolean checkDuelCondition(Effect effect) {
		Creature creature = effect.getEffector();
		if (creature instanceof Player) {
			if (!getOwner().isEnemy(creature) && effect.getTargetSlot() == SkillTargetSlot.DEBUFF.ordinal()) {
				return true;
			}
		}

		return false;
	}

	/**
	 * @param skillId
	 * @param skillLvl
	 * @param currentTime
	 * @param reuseDelay
	 */
	public void addSavedEffect(int skillId, int skillLvl, int remainingTime, long endTime, int noRemoveType) {
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);

		if (remainingTime <= 0)
			return;
		if (CustomConfig.ABYSSXFORM_LOGOUT && template.isDeityAvatar()) {
			
			if (System.currentTimeMillis() >= endTime)
				return;
			else
				remainingTime = (int)(endTime - System.currentTimeMillis());
		} 	
		getLoadEffectMap().put(new EffectsContainer(skillId, skillLvl, noRemoveType), remainingTime);
	}
	
	
	@Override
	public void broadCastEffects(Effect effect) {
		super.broadCastEffects(effect);
	}
	
	public Queue<Integer> getActiveTraps() {
		return activeTraps;
	}
}
