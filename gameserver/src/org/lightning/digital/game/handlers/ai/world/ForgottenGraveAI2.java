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
package org.lightning.digital.game.handlers.ai.world;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;


/**
 * @author Tibald
 *
 */
@AIName("forgottengrave")
public class ForgottenGraveAI2 extends GeneralNpcAI2 {
	
        private AtomicBoolean isSpawned = new AtomicBoolean(false);
        
	@Override
	public boolean canThink() {
		return false;
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
                        if (isSpawned.compareAndSet(false, true)) {
			rndSpawnInRange(283906, Rnd.get(1, 2));
                        rndSpawnInRange(283906, Rnd.get(1, 2));
                        }
	}
        
        private Npc rndSpawnInRange(int npcId, float distance) {
		float direction = Rnd.get(0, 199) / 100f;
		float x1 = (float) (Math.cos(Math.PI * direction) * distance);
		float y1 = (float) (Math.sin(Math.PI * direction) * distance);
		WorldPosition p = getPosition();
		return (Npc) spawn(npcId,p .getX() + x1, p .getY() + y1, p .getZ(), (byte) 0);
	}
}
