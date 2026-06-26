package org.lightning.digital.game.engines.ai.callbacks;

import org.lightning.digital.game.engines.ai.GeneralAIEvent;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.event.EventListener;

/**
 * @author Rolandas
 */
public class OnDieEventListener implements EventListener<GeneralAIEvent> {

	@Override
	public void onBeforeEvent(GeneralAIEvent event) {
		if (AIEventType.DIED == event.getEventType()) {
			event.setHandled(true);
		}
	}

	@Override
	public void onAfterEvent(GeneralAIEvent event) {
		if (AIEventType.DIED == event.getEventType()) {
			event.setHandled(true);
		}
	}

}
