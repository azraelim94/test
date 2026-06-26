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
package org.lightning.digital.game.engines.world;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.engines.WorldListener;
import org.lightning.digital.game.world.WorldMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 *
 */
public class WorldEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(WorldEngine.class);
	public static final WorldHandler DUMMY_INSTANCE_HANDLER = new GeneralWorldHandler();
	private Map<Integer, Class<? extends WorldHandler>> handlers = new HashMap<>();

	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			WorldListener handlers = new WorldListener();
			this.handlers = handlers.getWorldHandlers();
			log.info("[WorldEngine]: World engine load started");
			log.info("[WorldEngine]: load - " + getSize() + " world handlers.");
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize world handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	@Override
	public void shutdown() {
		this.handlers.clear();
		log.info("[WorldEngine]: Map engine shutdown complete");
	}

	@Override
	public int getSize() {
		return handlers.size();
	}
	
	public WorldHandler getNewWorldHandler(int worldId) {
		Class<? extends WorldHandler> worldClass = handlers.get(worldId);
		WorldHandler worldHandler = null;
		if (worldClass != null) {
			try {
				worldHandler = worldClass.newInstance();
			}
			catch (Exception ex) {
				log.warn("[WorldEngine]: Can't instantiate map handler " + worldId, ex);
			}
		}
		if (worldHandler == null) {
			worldHandler = DUMMY_INSTANCE_HANDLER;
		}
		return worldHandler;
	}

	final void addWorldHandlerClass(Class<? extends WorldHandler> handler) {
		WorldID worldAnnotation = handler.getAnnotation(WorldID.class);
		if (worldAnnotation != null) {
			handlers.put(worldAnnotation.value(), handler);
			return;
		}
	}

	public void onWorldCreate(WorldMap map) {
		map.getWorldHandler().onWorldCreate(map);
	}

	public static final WorldEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final WorldEngine instance = new WorldEngine();
	}
}
