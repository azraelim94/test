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
package org.lightning.digital.game.handlers.ai.instances.danuarReliquary;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;

/**
 * @author Ritsu
 *
 */
@AIName("vengeful_orb")
public class VengefulOrbAI2 extends NpcAI2 {

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		vengefulOrb();
	}

	private void vengefulOrb() {
		ThreadPoolManager.getInstance().schedule(() -> {
			AI2Actions.useSkill(VengefulOrbAI2.this, 21178);
			despawn();
		}, 100);
	}

	private void despawn() {
		ThreadPoolManager.getInstance().schedule(() -> {

			getOwner().getController().onDelete();

		}, 13000);
	}
}
