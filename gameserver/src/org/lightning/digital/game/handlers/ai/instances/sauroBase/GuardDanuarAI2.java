package org.lightning.digital.game.handlers.ai.instances.sauroBase;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;

@AIName("danuar")
public class GuardDanuarAI2 extends NpcAI2 {

	private Future<?> skillTask;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		startpower();
	}

	private void startpower() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			AI2Actions.targetSelf(GuardDanuarAI2.this);
			AI2Actions.useSkill(GuardDanuarAI2.this, 21185);
		}, 3000, 5000);
	}

	private void cancelskillTask() {
		if (skillTask != null && !skillTask.isCancelled()) {
			skillTask.cancel(true);
		}
	}

	@Override
	protected void handleDied() {
		cancelskillTask();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		cancelskillTask();
		super.handleDespawned();
	}
}