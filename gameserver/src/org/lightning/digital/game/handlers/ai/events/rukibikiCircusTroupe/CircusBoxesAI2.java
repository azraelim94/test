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
package org.lightning.digital.game.handlers.ai.events.rukibikiCircusTroupe;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;

/**
 *
 * @author Ritsu
 */
@AIName("circusboxes")
public class CircusBoxesAI2 extends NpcAI2 {

	private Future<?> spawnJesterTask;

	@Override
	protected void handleSpawned() {
		spawnJester();
		super.handleSpawned();
	}

	@Override
	protected void handleDespawned() {
		cancelspawnJesterTask();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		NpcShoutsService.getInstance().sendMsg(getOwner(), 1501144, getObjectId(), 0, 0);
		cancelspawnJesterTask();
		super.handleDied();
	}

	private void cancelspawnJesterTask(){
		if (spawnJesterTask != null && !spawnJesterTask.isDone()) {
			spawnJesterTask.cancel(true);
		}
	}

	private void spawnJester() {
		spawnJesterTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				int count = Rnd.get(3,5);
				for (int i=0; i < count; i++) {
					switch (getOwner().getNpcId()) {
						case 831348:
							rndSpawn(233462);
							break;
						case 831349:
							rndSpawn(233463);
							break;
						default: 
							return;
					}
					getOwner().getController().delete();
				}
			}
		}, 33000);
	}

	private void rndSpawn(int npcId) {
		float direction = Rnd.get(0, 180) / 100f;
		int distance = Rnd.get(3, 8);
		float x1 = (float) (Math.cos(Math.PI * direction) * distance);
		float y1 = (float) (Math.sin(Math.PI * direction) * distance);
		WorldPosition p = getPosition();
		spawn(npcId, p.getX() + x1, p.getY() + y1, p.getZ(), (byte) 0);
	}
}