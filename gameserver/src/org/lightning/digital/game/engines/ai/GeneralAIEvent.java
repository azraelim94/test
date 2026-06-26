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
package org.lightning.digital.game.engines.ai;

import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.event.AbstractEvent;


/**
 * @author Rolandas
 *
 */
public class GeneralAIEvent extends AbstractEvent<AbstractAI> {

	private static final long serialVersionUID = 5936695693551359627L;

	private final AIEventType eventType;

	public GeneralAIEvent(AbstractAI source, AIEventType eventType) {
		super(source);
		this.eventType = eventType;
	}

	public AIEventType getEventType() {
		return eventType;
	}

}
