/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.siege;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.stats.container.CreatureLifeStats;

/**
 * @author xTz
 */
@AIName("spring")
public class SpringAI2 extends NpcAI2 {

	@Override
	public void handleSpawned() {
		startSchedule();
	}

	private void startSchedule() {
		ThreadPoolManager.getInstance().schedule(() -> {
			checkForHeal();
		}, 5000);
	}

	private void checkForHeal() {
		if (!isAlreadyDead() && getPosition().isSpawned()) {
			for (VisibleObject object : getKnownList().getKnownObjects().values()) {
				Creature creature = (Creature) object;
				CreatureLifeStats<?> lifeStats = creature.getLifeStats();
				if (isInRange(creature, 10) && !creature.getEffectController().hasAbnormalEffect(19116)
						&& !lifeStats.isAlreadyDead() && (lifeStats.getCurrentHp() < lifeStats.getMaxHp()))
					if (creature instanceof SiegeNpc) {
						SiegeNpc npc = (SiegeNpc) creature;
						if (getObjectTemplate().getRace() == npc.getObjectTemplate().getRace()) {
							doHeal();
							break;
						}
					} else if (creature instanceof Player) {
						Player player = (Player) creature;
						if (getObjectTemplate().getRace() == player.getRace() && player.isOnline()) {
							doHeal();
							break;
						}
					}
			}
			startSchedule();
		}
	}

	private void doHeal() {
		AI2Actions.targetSelf(this);
		AI2Actions.useSkill(this, 19116);
	}
}
