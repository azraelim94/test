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

import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
public class DecayTask implements Runnable {

	private final int npcId;

	public DecayTask(int npcId) {
		this.npcId = npcId;
	}

	@Override
	public void run() {
		VisibleObject visibleObject = World.getInstance().findVisibleObject(npcId);
		if (visibleObject != null) {
			visibleObject.getController().onDelete();
		}
	}
}
