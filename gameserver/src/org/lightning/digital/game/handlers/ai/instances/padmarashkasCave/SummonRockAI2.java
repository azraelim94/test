package org.lightning.digital.game.handlers.ai.instances.padmarashkasCave;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;

/**
 * @author WeRn
 */
@AIName("summonrock")
public class SummonRockAI2 extends AggressiveNpcAI2 {

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (!isAlreadyDead()) {
				AI2Actions.targetSelf(this);
				AI2Actions.useSkill(this, 19180);
			}
		}, 5000, 5000);
	}
}
