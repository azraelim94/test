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

import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author Rolandas
 *
 */
public class SimpleAbyssGuardHandler {

	public static void onCreatureMoved(NpcAI2 npcAI, Creature creature) {
		checkAggro(npcAI, creature);
	}

	/**
	 * @param npcAI
	 * @param creature
	 */
	public static void onCreatureSee(NpcAI2 npcAI, Creature creature) {
		checkAggro(npcAI, creature);
	}

	protected static void checkAggro(NpcAI2 ai, Creature creature) {
		if (!(creature instanceof Npc)) {
			CreatureEventHandler.checkAggro(ai, creature);
			return;
		}

		Npc owner = ai.getOwner();
		if (creature.getLifeStats().isAlreadyDead() || !owner.canSee(creature))
			return;

		Npc npc = ((Npc) creature);
		if (!npc.isEnemy(creature)
				|| npc.getLevel() < 2)
			return;

		// Creatures which are under attack not handled
		if (creature.getTarget() != null)
			return;

		if (!owner.getActiveRegion().isMapRegionActive())
			return;

		if (!ai.isInState(AIState.FIGHT)
				&& (MathUtil.isIn3dRange(owner, creature, owner.getAggroRange()))) {
			if (GeoEngine.getInstance().canSee(owner, creature)) {
				if (!ai.isInState(AIState.RETURNING))
					ai.getOwner().getMoveController().storeStep();
				ai.onCreatureEvent(AIEventType.CREATURE_AGGRO, creature);
			}
		}
	}

}