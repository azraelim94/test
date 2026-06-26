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
package org.lightning.digital.game.handlers.instances.abyss;

import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;

/**
 * @author Cheatkiller
 *
 */
@InstanceID(301300000)
public class KrotanBattleInstance extends KrotanBattleInstance_L {

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		super.onDie(npc, lastAttacker);
	}

	@Override
	protected void spawnChests(Npc npc) {
		if (!rewarded) {
			rewarded = true; //safety mechanism
			spawn(702288, 575.6636f, 853.2475f, 199.37367f, (byte) 63);
			spawn(702288, 571.56036f, 869.93604f, 199.37367f, (byte) 69);
			spawn(702288, 560.082f, 882.97943f, 199.37367f, (byte) 76);
			spawn(702288, 545.4042f, 892.1157f, 199.37367f, (byte) 83);
			spawn(702288, 528.2692f, 895.10614f, 199.37366f, (byte) 89);
			spawn(702288, 511.3643f, 891.9409f, 199.37367f, (byte) 96);
			spawn(702288, 496.22192f, 883.09937f, 199.37367f, (byte) 103);
			spawn(702288, 484.93253f, 869.89667f, 199.37427f, (byte) 109);
			spawn(702288, 479.12225f, 853.5763f, 199.37297f, (byte) 116);
			spawn(702288, 478.9662f, 836.40704f, 199.37367f, (byte) 2);
			spawn(702288, 485.365f, 820.3497f, 199.45955f, (byte) 9);
			spawn(702291, 576.4634f, 837.3374f, 199.7f, (byte) 56); // Treasure Room Chest
		}
	}

	@Override
	protected void artifactSpawns(Npc npc) {
		// Only for legion instance
	}
}
