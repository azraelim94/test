/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.events;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.EventHandler;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 *
 */
public class EventEngine implements GameEngine {
	
	private Map<Integer, Class<? extends EventHandler>> eventHandlers = new HashMap<>();
	private static final EventHandler DUMMY_EVENT_HANDLER = new GeneralEventHandler();

	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			EventsListener eventsHandlers = new EventsListener();
			this.eventHandlers = eventsHandlers.getEventsHandlers();
			LoggerManager.info("Event engine load started", LoggerType.EVENT_SYSTEM);
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize event handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	@Override
	public void shutdown() {
		this.eventHandlers.clear();
		LoggerManager.info("Event engine shutdown.", LoggerType.EVENT_SYSTEM);
	}

	@Override
	public int getSize() {
		return this.eventHandlers.size();
	}
	
	public EventHandler getNewEventHandler(int eventId) {
		Class<? extends EventHandler> eventClass = eventHandlers.get(eventId);
		EventHandler eventHandler = null;
		if (eventClass != null) {
			try {
				eventHandler = eventClass.newInstance();
			}
			catch (Exception ex) {
				LoggerManager.warn("Can't instantiate event handler " + eventId + " " + ex, LoggerType.EVENT_SYSTEM);
			}
		}
		if (eventHandler == null) {
			eventHandler = DUMMY_EVENT_HANDLER;
		}
		return eventHandler;
	}

	final void addEventHandlerClass(Class<? extends EventHandler> handler) {
		EventID eventAnnotation = handler.getAnnotation(EventID.class);
		if (eventAnnotation != null) {
			eventHandlers.put(eventAnnotation.value(), handler);
			return;
		}
	}
	
	public void onEventCreate(WorldMapInstance instance) {
		instance.getEventHandler().onEventCreate(instance);
	}

	public static final EventEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final EventEngine instance = new EventEngine();
	}
}
