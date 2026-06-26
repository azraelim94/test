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
package org.lightning.digital.game.model.templates.custom_events_schedule;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import com.aionemu.commons.utils.Rnd;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name ="schedule_group2")
public class ScheduleGroup2 {

	private final int MAX_ATTEMPTS = 5;
	
	@XmlElement(name = "events_list")
	private List<EventsList> schedule;
	@XmlAttribute(name = "name")
	private String name;
	@XmlAttribute(name = "cron")
	private String cron;
	@XmlAttribute(name = "duration")
	private int duration;
	@XmlTransient
	private int counter;
	
	/**
	 * @return the schedule
	 */
	public List<EventsList> getSchedule() {
		return schedule;
	}
	
	public int getRandomEvent() {
		EventsList randomList = schedule.get(Rnd.get(0, schedule.size() - 1));
		if(randomList.getIds().isEmpty()) { 
			if(counter < MAX_ATTEMPTS) { //to prevent StackOverFlow
				counter++;
				return getRandomEvent();
			}
			else {
				counter = 0;
				return 0;
			}
		}
		else {
			return randomList.getIds().get(Rnd.get(0, randomList.getIds().size() - 1));
		}
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return the cron
	 */
	public String getCron() {
		return cron;
	}

	/**
	 * @return the duration
	 */
	public int getDuration() {
		return duration;
	}

	public List<EventsList> getList() {
		return schedule;
	}
}
