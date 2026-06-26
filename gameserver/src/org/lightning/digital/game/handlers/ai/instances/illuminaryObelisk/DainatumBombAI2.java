/*
 * Dainatum Bomb
 * The Illuminary Obelisk 4.5
 */
package org.lightning.digital.game.handlers.ai.instances.illuminaryObelisk;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;

/**
 * @author M.O.G. Dision
 */

@AIName("dainatum_mine")
public class DainatumBombAI2 extends AggressiveNpcAI2 {

	private Future<?> TasksBomb;
	private boolean isCancelled;

	@Override
	protected void handleSpawned() {
		SkillActive();
		super.handleSpawned();
	}

	private void DainatumBomb(int skillId) {
		SkillEngine.getInstance().getSkill(getOwner(), skillId, 65, getOwner()).useNoAnimationSkill();
	}

	private void SkillActive() {

		TasksBomb = ThreadPoolManager.getInstance().schedule(() -> {
			if (isAlreadyDead() && isCancelled == true) {
				CancelTask();
			} else {
				DainatumBomb(21275);
			}
		}, 2000);

		TasksBomb = ThreadPoolManager.getInstance().schedule(() -> {
			if (isAlreadyDead() && isCancelled == true) {
				CancelTask();
			} else {
				Npc npc = getOwner();
				NpcActions.delete(npc);
			}
		}, 6000);
	}

	private void CancelTask() {
		if (TasksBomb != null && !TasksBomb.isCancelled()) {
			TasksBomb.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		CancelTask();
		isCancelled = true;
	}

}