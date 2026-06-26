package org.lightning.digital.game.services.siegeservice;

import org.lightning.digital.game.engines.ai.GeneralAIEvent;
import org.lightning.digital.game.engines.ai.callbacks.OnDieEventListener;
import org.lightning.digital.game.services.SiegeService;

public class SiegeBossDeathListener extends OnDieEventListener {

	private final Siege<?> siege;

	public SiegeBossDeathListener(Siege<?> siege) {
		this.siege = siege;
	}

	@Override
	public void onBeforeEvent(GeneralAIEvent event) {
		super.onBeforeEvent(event);
	}

	@Override
	public void onAfterEvent(GeneralAIEvent event) {
		if (event.isHandled()) {
			siege.setBossKilled(true);
			SiegeService.getInstance().stopSiege(siege.getSiegeLocationId());
		}
	}

}
