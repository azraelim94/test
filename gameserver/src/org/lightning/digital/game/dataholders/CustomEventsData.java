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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.PlayerClass;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "custom_events")
@XmlAccessorType(XmlAccessType.FIELD)
public class CustomEventsData {

	@XmlElement(name = "custom_event")
	private List<CustomEvent> events;
	
	@XmlTransient
	private HashMap<Integer, CustomEvent> eventsById = new HashMap<Integer, CustomEvent>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(events == null)
			events = new ArrayList<CustomEvent>();
		for(CustomEvent loc : events) {
			setAllowedClasses(loc);
			setUniqueClasses(loc);
			eventsById.put(loc.getEventId(), loc);
			loc.SERVER_VARIABLES_KEY = "event_id_"+loc.getEventId()+"_avg_time";
		}
		events.clear();
		events = null;
	}
	
	private void setAllowedClasses(CustomEvent event) {
		PlayerClass[] allowed = null;
		if(event.aClasses == null) {
			allowed = new PlayerClass[] {PlayerClass.ALL};
		}
		else {
			if(event.aClasses.contains(",")) {
				String[] data = event.aClasses.split(",");
				allowed = new PlayerClass[data.length];
				for(int i = 0; i < data.length; i++)
					allowed[i] = PlayerClass.valueOf(data[i]);
			}
			else {
				allowed = new PlayerClass[] {PlayerClass.valueOf(event.aClasses)};
			}
		}
		event.setAllowedClasses(allowed);
	}
	
	private void setUniqueClasses(CustomEvent event) {
		PlayerClass[] unique = null;
		if(event.getRegProperties().uClasses == null) {
			unique = new PlayerClass[] {PlayerClass.ALL};
		}
		else {
			if(event.getRegProperties().uClasses.contains(",")) {
				String[] data = event.getRegProperties().uClasses.split(",");
				unique = new PlayerClass[data.length];
				for(int i = 0; i < data.length; i++)
					unique[i] = PlayerClass.valueOf(data[i]);
			}
			else {
				unique = new PlayerClass[] {PlayerClass.valueOf(event.getRegProperties().uClasses)};
			}
		}
		event.getRegProperties().setUniqueClasses(unique);
	}

	public CustomEvent getCustomEvent(int eventId) {
		return eventsById.get(eventId);
	}
	
	public Collection<CustomEvent> getCustomEvents() {
		return eventsById.values();
	}
	
	public int size() {
		return eventsById.size();
	}
	
}
