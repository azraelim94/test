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
package org.lightning.digital.game.handlers.ai.instances.eternalBastion;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;

import com.aionemu.commons.utils.Rnd;


/**
 * @author Cheatkiller
 *
 */
@AIName("eb_wallsattacker")
public class PashidSiegeVolatileAI2 extends AggressiveNpcAI2 {
	
	@Override
	public void handleSpawned() {
		super.handleSpawned();
		attackWall();
		detonation();
	}
	
	private void attackWall() {
		final Npc wall = getPosition().getWorldMapInstance().getNpc(831333);
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				getOwner().getAggroList().addDamage(wall, 1000);
			}
		}, 3000);
	}
	
	private void detonation() {
		ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				if (getOwner() == null || isAlreadyDead())
					return;
				AI2Actions.useSkill(PashidSiegeVolatileAI2.this, getOwner().getNpcId() == 231150 ? 21259 : 21272);
			}
		}, Rnd.get(10000, 30000));
	}
}
