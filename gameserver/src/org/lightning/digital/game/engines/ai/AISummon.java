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
package org.lightning.digital.game.engines.ai;

import org.lightning.digital.game.controllers.SummonController;
import org.lightning.digital.game.controllers.movement.SummonMoveController;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;

/**
 *
 * @author xTz
 */
@AIName("summon")
public class AISummon extends AITemplate {

	@Override
	public Summon getOwner() {
		return (Summon) super.getOwner();
	}

	protected NpcTemplate getObjectTemplate() {
		return getOwner().getObjectTemplate();
	}

	protected SpawnTemplate getSpawnTemplate() {
		return getOwner().getSpawn();
	}

	protected Race getRace() {
		return getOwner().getRace();
	}

	protected Player getMaster() {
		return getOwner().getMaster();
	}

	protected SummonMoveController getMoveController() {
		return getOwner().getMoveController();
	}

	protected SummonController getController() {
		return getOwner().getController();
	}
}
