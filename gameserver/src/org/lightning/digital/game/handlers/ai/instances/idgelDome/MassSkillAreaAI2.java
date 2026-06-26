/*
 * Runatoriun 4.7.0
 * Fire Active
 */
package org.lightning.digital.game.handlers.ai.instances.idgelDome;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;

/**
 * @author Dision
 * M.O.G. Devs Team
 */
@AIName("runatorium_skillarea")
public class MassSkillAreaAI2 extends AggressiveNpcAI2 {
	
	private Future<?> tasks;

	@Override
	protected void handleSpawned() {
		fxmonActive();
	}

	private void skill(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, 65, getOwner()).useNoAnimationSkill();
	}

	private void fxmonActive() {

		tasks = ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (getNpcId() == 702404 || getNpcId() == 702404) {
					skill(21648);
				}
				else if (getNpcId() == 702320) {
					skill(21557);
				}
				else if (getNpcId() == 205356) {
					skill(21559);
				}

				ThreadPoolManager.getInstance().schedule(new Runnable() {

					@Override
					public void run() {
						Npc npc = getOwner();
						NpcActions.delete(npc);
					}
				}, 10000);
			}
		}, 1000);
	}

	private void cancelTask() {
		if (tasks != null && !tasks.isCancelled()) {
			tasks.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelTask();
	}
  
}