/*
 * Dainatum Healers
 * The Illuminary Obelisk 4.5
 */
package org.lightning.digital.game.handlers.ai.instances.illuminaryObelisk;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.skillengine.SkillEngine;

/**
 * @author M.O.G. Dision
 */

@AIName("dainatum_healers")
public class DainatumHealersAI2 extends GeneralNpcAI2 {

	private Future<?> SkillTasks;
	private boolean isCancelled;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillActive();
	}

	private void HealDainatum(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, 65, getOwner()).useNoAnimationSkill();
	}

	private void SkillActive() {

		SkillTasks = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead() && isCancelled == true) {
				CancelTask();
			} else {
				HealDainatum(21535);
			}
		}, 1000, 10000);
	}

	private void CancelTask() {
		if (SkillTasks != null && !SkillTasks.isCancelled()) {
			SkillTasks.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		CancelTask();
		isCancelled = true;
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
	}
}