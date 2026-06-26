/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.handlers.ai.instances.eternalBastion;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;

/**
 * @author ViAl
 */
@AIName("bomb_barrel")
public class BombBarrelAI2 extends NpcAI2 {

	private AtomicBoolean exploded = new AtomicBoolean(false);
	
	@Override
	protected void handleAttack(Creature creature) {
		if(exploded.compareAndSet(false, true)) {
			AI2Actions.useSkill(this, 18407);
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					AI2Actions.deleteOwner(BombBarrelAI2.this);
				}

			}, 1500);
		}
	}

}
