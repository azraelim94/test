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
package org.lightning.digital.game.engines;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.engines.zone.handler.ZoneHandler;
import org.lightning.digital.game.engines.zone.handler.ZoneNameAnnotation;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ClassFinder;

/**
 * @author WeRn
 *
 */
public class ZonesListener {
	
	private static final Logger log = LoggerFactory.getLogger(ZonesListener.class);
	private List<Class<?>> classes;
	private final Map<ZoneName, Class<? extends ZoneHandler>> ZoneHandlers = new HashMap<>();
	
	public ZonesListener() {
		this.classes = ClassFinder.find("org.lightning.digital.game.handlers.zones");
		for (Class<?> clazz : classes) {
			@SuppressWarnings("unchecked")
			Class<? extends ZoneHandler> handler = (Class<? extends ZoneHandler>) clazz;
			
			ZoneNameAnnotation idAnnotation = handler.getAnnotation(ZoneNameAnnotation.class);
			if (idAnnotation != null) {
				String[] zoneNames = idAnnotation.value().split(" ");
				for (String zoneNameString : zoneNames) {
					try {
						ZoneName zoneName = ZoneName.get(zoneNameString.trim());
						if (zoneName == ZoneName.get("NONE")) {
							throw new RuntimeException();
						}
						if (!ZoneHandlers.containsKey(zoneName)) {
							ZoneHandlers.put(zoneName, handler);
						} else {
							log.error(
									"duplicate class: " + handler.getName().toString() + " Annotation: " + zoneName + ".");
						}
					} catch (Exception e) {
						log.warn("Missing ZoneName: " + idAnnotation.value());
					}
				}
			}
		}
	}
	
	public Map<ZoneName, Class<? extends ZoneHandler>> getZoneHandlers() {
		return ZoneHandlers;
	}
}
