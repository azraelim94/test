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
package org.lightning.digital.game.handlers.ai.events.rukibikiCircusTroupe;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;


/**
 * @author Ritsu
 *
 */
@AIName("nightmarelordheiramuneclone")
public class NightmareLordHeiramuneCloneAI2 extends AggressiveNpcAI2 {
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		heal();
	}

	private void heal() {
		Future<?> task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			Npc boss = getPosition().getWorldMapInstance().getNpc(233467);
			if (boss != null && !NpcActions.isAlreadyDead(boss)) {
				SkillEngine.getInstance().getSkill(getOwner(), 21342, 1, boss).useSkill();
			}
			else
				AI2Actions.deleteOwner(NightmareLordHeiramuneCloneAI2.this);
		}, 5000, 10000);
		getOwner().getController().addTask(TaskId.SKILL_USE, task);
	}
}

