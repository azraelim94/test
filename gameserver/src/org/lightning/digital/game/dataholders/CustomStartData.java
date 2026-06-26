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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.services.custom.customStart.CustomStart;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "custom_starts")
public class CustomStartData {
	
	@XmlElement(name ="custom_start")
	private List<CustomStart> customStarts;

	private Map<PlayerClass, CustomStart> customStartByElyos = new HashMap<>();
	private Map<PlayerClass, CustomStart> customStartByAsmodians = new HashMap<>();
	private Map<Race, CustomStart> customStartAll = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(customStarts == null)
			customStarts = new ArrayList<CustomStart>();
		for(CustomStart cs : customStarts) {
			if (cs.getRace() == Race.ELYOS) 
				customStartByElyos.put(cs.getPlayerClass(), cs);
			if (cs.getRace() == Race.ASMODIANS) 
				customStartByAsmodians.put(cs.getPlayerClass(), cs);
			customStartAll.put(cs.getRace(), cs);
		}
		customStarts.clear();
		customStarts = null;
	}
	
	public CustomStart getElyosCustomStart(PlayerClass playerClass) {
		return customStartByElyos.get(playerClass);
	}
	
	public CustomStart getAsmodiansCustomStart(PlayerClass playerClass) {
		return customStartByAsmodians.get(playerClass);
	}
	
	public Collection<CustomStart> getElyosCustomStarts() {
		return customStartAll.values();
	}
	
	public int size() {
		return this.customStartAll.size();
	}
}
