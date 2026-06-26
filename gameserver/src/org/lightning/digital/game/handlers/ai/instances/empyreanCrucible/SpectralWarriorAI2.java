/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.empyreanCrucible;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.instance.StageType;

/**
 *
 * @author Luzien
 */
@AIName("spectral_warrior")
public class SpectralWarriorAI2 extends AggressiveNpcAI2 {

	private AtomicBoolean isDone = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 50 && isDone.compareAndSet(false, true)) {
			getPosition().getWorldMapInstance().getInstanceHandler().onChangeStage(StageType.START_STAGE_6_ROUND_5);

			ThreadPoolManager.getInstance().schedule(() -> {
				resurrectAllies();
			}, 2000);
		}
	}

	private void resurrectAllies() {
		for (VisibleObject obj : getKnownList().getKnownObjects().values()) {
			if (obj instanceof Npc) {
				Npc npc = (Npc) obj;

				if (npc == null || NpcActions.isAlreadyDead(npc))
					continue;

				switch (npc.getNpcId()) {
				case 205413:
					spawn(217576, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading());
					NpcActions.delete(npc);
					break;
				case 205414:
					spawn(217577, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading());
					NpcActions.delete(npc);
					break;
				}
			}
		}
	}
}
