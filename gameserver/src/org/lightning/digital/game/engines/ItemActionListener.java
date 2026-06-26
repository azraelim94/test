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

import org.lightning.digital.game.engines.itemAction.ItemActionHandler;
import org.lightning.digital.game.engines.itemAction.ItemActionID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ClassFinder;

/**
 * @author WeRn
 *
 */
public class ItemActionListener {
	
	private static final Logger log = LoggerFactory.getLogger(ItemActionListener.class);
	private List<Class<?>> classes;
	private final Map<Integer, Class<? extends ItemActionHandler>> handlers = new HashMap<>();
	
	public ItemActionListener() {
		this.classes = ClassFinder.find("org.lightning.digital.game.handlers.itemActions");
		
		for (Class<?> clazz : classes) {
			@SuppressWarnings("unchecked")
			Class<? extends ItemActionHandler> handler = (Class<? extends ItemActionHandler>) clazz;
			
			ItemActionID ActionAnnotation = handler.getAnnotation(ItemActionID.class);
			if (ActionAnnotation != null) {
				if (!handlers.containsKey(ActionAnnotation.value())) {
					handlers.put(ActionAnnotation.value(), handler);
				} else {
					log.error("duplicate class: " + handler.getName().toString() + " Annotation: " + ActionAnnotation.value() + ".");
				}
			}
		}
	}
	
	public Map<Integer, Class<? extends ItemActionHandler>> getItemActionHandlers() {
		return handlers;
	}
}
