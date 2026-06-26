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

import org.lightning.digital.game.engines.instance.handler.InstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ClassFinder;

/**
 * @author WeRn
 *
 */
public class InstancesListener {
	
	private static final Logger log = LoggerFactory.getLogger(InstancesListener.class);
	private List<Class<?>> classes;
	private final Map<Integer, Class<? extends InstanceHandler>> InstanceHandlers = new HashMap<>();
	
	public InstancesListener() {
		this.classes = ClassFinder.find("org.lightning.digital.game.handlers.instances");
		for (Class<?> clazz : classes) {
			@SuppressWarnings("unchecked")
			Class<? extends InstanceHandler> handler = (Class<? extends InstanceHandler>) clazz;
			
			InstanceID idAnnotation = handler.getAnnotation(InstanceID.class);
			if (idAnnotation != null) {
				if (!InstanceHandlers.containsKey(idAnnotation.value())) {
					InstanceHandlers.put(idAnnotation.value(), handler);
				} else {
					log.error("duplicate class: " + handler.getName().toString() + " Annotation: " + idAnnotation.value()
							+ ".");
				}
			}
		}
	}
	
	public Map<Integer, Class<? extends InstanceHandler>> getInstancesHandlers() {
		return InstanceHandlers;
	}
}
