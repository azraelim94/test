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
package org.lightning.digital.game.handlers.ai.instances.elementisForest;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Luzien
 */
@AIName("canyonmark")
public class CanyonMarkAI2 extends AggressiveNpcAI2 {
	
	private Creature target;
	
	@Override
	public void handleSpawned() {
		super.handleSpawned();
		markTarget();
	}
	
	private void markTarget() {
		ThreadPoolManager.getInstance().schedule(() -> {
				target = (Creature) getOwner().getTarget();
				if (target != null) {
					AI2Actions.useSkill(CanyonMarkAI2.this, 19504);
		
		
					ThreadPoolManager.getInstance().schedule(() -> {
							if (!isAlreadyDead()) {
								AI2Actions.targetCreature(CanyonMarkAI2.this, target);
								AI2Actions.useSkill(CanyonMarkAI2.this, 19505);
								AI2Actions.deleteOwner(CanyonMarkAI2.this);
							}
					}, Rnd.get(5,10) * 1000);
					
				}
				else
					AI2Actions.deleteOwner(CanyonMarkAI2.this);
		}, 5000);
	}
}