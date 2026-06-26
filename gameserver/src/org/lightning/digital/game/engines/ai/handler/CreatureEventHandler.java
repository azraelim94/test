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
package org.lightning.digital.game.engines.ai.handler;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npc.NpcTemplateType;
import org.lightning.digital.game.services.TribeRelationService;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author ATracer
 */
public class CreatureEventHandler {

	/**
	 * @param npcAI
	 * @param creature
	 */
	public static void onCreatureMoved(NpcAI2 npcAI, Creature creature) {
		checkAggro(npcAI, creature);
		if (creature instanceof Player) {
			Player player = (Player) creature;
			AchievementEngine.getInstance().onAtDistance(new AchievementEnv(npcAI.getOwner(), player, 0));
			QuestEngine.getInstance().onAtDistance(new QuestEnv(npcAI.getOwner(), player, 0, 0));
		}
	}

	/**
	 * @param npcAI
	 * @param creature
	 */
	public static void onCreatureSee(NpcAI2 npcAI, Creature creature) {
		checkAggro(npcAI, creature);
		if (creature instanceof Player) {
			Player player = (Player) creature;
			AchievementEngine.getInstance().onAtDistance(new AchievementEnv(npcAI.getOwner(), player, 0));
			QuestEngine.getInstance().onAtDistance(new QuestEnv(npcAI.getOwner(), player, 0, 0));
		}
	}


	/**
	 * @param ai
	 * @param creature
	 */
	protected static void checkAggro(NpcAI2 ai, Creature creature) {
		Npc owner = ai.getOwner();
		
		if (ai.isInState(AIState.FIGHT))
			return;
		
		if (creature.getLifeStats().isAlreadyDead())
			return;

		if (!owner.canSee(creature))
			return;
		
		if (owner.getEffectController().isAbnormalState(AbnormalState.SANCTUARY))
			return;

		if (!owner.getActiveRegion().isMapRegionActive())
			return;

		boolean isInAggroRange = false;

		if (ai.poll(AIQuestion.CAN_SHOUT)) {
			int shoutRange = owner.getObjectTemplate().getMinimumShoutRange();
			double distance = MathUtil.getDistance(owner, creature);
			if (distance <= shoutRange) {
				ShoutEventHandler.onSee(ai, creature);
				isInAggroRange = shoutRange <= owner.getAggroRange();
			}
		}

		if (!ai.isInState(AIState.FIGHT)
				&& (isInAggroRange || MathUtil.isIn3dRange(owner, creature, owner.getAggroRange()))) {
			if (checkAggroRelation(owner, creature) && GeoEngine.getInstance().canSee(owner, creature)) {
				if (!ai.isInState(AIState.RETURNING))
					ai.getOwner().getMoveController().storeStep();
				if (ai.canThink())
					ai.onCreatureEvent(AIEventType.CREATURE_AGGRO, creature);
			}
		}
	}
	
	private static boolean checkAggroRelation(Npc owner, Creature creature) {
		if (TribeRelationService.isAggressive(owner, creature) && owner.isEnemy(creature)) {
			if (creature.getLevel() - owner.getLevel() < 10 || owner.getObjectTemplate().getNpcTemplateType() == NpcTemplateType.ABYSS_GUARD) {
				return true;
			}
		}
		return false;
	}
}