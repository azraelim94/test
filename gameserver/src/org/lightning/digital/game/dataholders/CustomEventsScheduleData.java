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

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.templates.custom_events_schedule.ScheduleGroup2;

/**
 * @author Alexey
 *
 */
@XmlRootElement(name = "custom_events_schedule")
public class CustomEventsScheduleData {
	@XmlElement(name ="schedule_group2")
	private List<ScheduleGroup2> scheduleGroups;

	/**
	 * @return the scheduleGroups
	 */
	public List<ScheduleGroup2> getScheduleGroups() {
		return scheduleGroups;
	}
	
	public int size() {
		return this.scheduleGroups.size();
	}
}
