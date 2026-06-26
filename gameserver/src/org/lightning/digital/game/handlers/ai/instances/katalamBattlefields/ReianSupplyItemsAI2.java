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
package org.lightning.digital.game.handlers.ai.instances.katalamBattlefields;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ChestAI2;
import org.lightning.digital.game.model.gameobjects.Npc;


/**
 * @author Cheatkiller
 *
 */
@AIName("reiansupplyitems")
public class ReianSupplyItemsAI2 extends ChestAI2 {
	
	private Npc flag;
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		flag = (Npc)spawn(801959, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		if (flag != null)
			flag.getController().onDelete();
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		if (flag != null)
			flag.getController().onDelete();
	}
}
