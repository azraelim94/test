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
package org.lightning.digital.game.engines.events.templates;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "schedule")
public class Schedule {
	@XmlAttribute(name = "start")
	private String startExpression;
	@XmlAttribute(name = "duration")
	private int duration;
	@XmlAttribute(name = "schedule_type")
	private ScheduleType scheduleType;
	
	public String getStartExpression() {
		return startExpression;
	}
	
	public int getDuration() {
		return duration;
	}
	
	public ScheduleType getScheduleType() {
		return scheduleType;
	}

	@XmlTransient
	public enum ScheduleType {
		SELF_EXPRESSION,
		TEST,
		
		RANDOM_RVR,
		RANDOM_RVR_AFTER_SOURCE,
		RANDOM_RVR_AFTER_SIEGE,
		RANDOM_RVR_TIAMARANTAS_EYE,
		RANDOM_FFA,
		RANDOM_FFA_NIGHT,
		RANDOM_FFA_AFTER_SOURCE,
		RANDOM_FFA_AFTER_SIEGE,
		RANDOM_DUOFFA_DAY,
		RANDOM_DUOFFA_EVENING,
		RANDOM_MIX_3x3,
		RANDOM_BG,
		RANDOM_BG_AFTER_SOURCE,
		RANDOM_BG_AFTER_SIEGE,
		RANDOM_BG_6X6,
		TOURNAMENT,
		INSTANCES,
		RANDOM_MIX_FIGHT_2,
		BATTLE_EVENT;
	}
}
