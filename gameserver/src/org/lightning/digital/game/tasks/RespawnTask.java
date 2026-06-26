/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.services.RespawnService;

/**
 * @author WeRn
 *
 */
public class RespawnTask implements Runnable {

	private final SpawnTemplate spawn;
	private final int instanceId;

	public RespawnTask(SpawnTemplate spawn, int instanceId) {
		this.spawn = spawn;
		this.instanceId = instanceId;
	}

	@Override
	public void run() {
		VisibleObject visibleObject = spawn.getVisibleObject();
		if (visibleObject != null && visibleObject instanceof Npc) {
			((Npc) visibleObject).getController().cancelTask(TaskId.RESPAWN);
		}
		RespawnService.respawn(spawn, instanceId);
	}
}
