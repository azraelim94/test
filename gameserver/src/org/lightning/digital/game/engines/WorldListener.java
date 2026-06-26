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
package org.lightning.digital.game.engines;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.engines.world.WorldHandler;
import org.lightning.digital.game.engines.world.WorldID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ClassFinder;

/**
 * @author WeRn
 *
 */
public class WorldListener {

	private static final Logger log = LoggerFactory.getLogger(WorldListener.class);
	private List<Class<?>> classes;
	private final Map<Integer, Class<? extends WorldHandler>> handlers = new HashMap<>();
	
	public WorldListener() {
		this.classes = ClassFinder.find("org.lightning.digital.game.handlers.world");
		for (Class<?> clazz : classes) {
			@SuppressWarnings("unchecked")
			Class<? extends WorldHandler> handler = (Class<? extends WorldHandler>) clazz;
			
			WorldID idAnnotation = handler.getAnnotation(WorldID.class);
			if (idAnnotation != null) {
				if (!handlers.containsKey(idAnnotation.value())) {
					handlers.put(idAnnotation.value(), handler);
				} else {
					log.error("duplicate class: " + handler.getName().toString() + " Annotation: " + idAnnotation.value()
							+ ".");
				}
			}
		}
	}
	
	public Map<Integer, Class<? extends WorldHandler>> getWorldHandlers() {
		return handlers;
	}
}
