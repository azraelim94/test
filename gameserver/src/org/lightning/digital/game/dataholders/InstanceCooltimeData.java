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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.joda.time.DateTime;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.InstanceCooltime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author VladimirZ
 */
@XmlAccessorType(XmlAccessType.NONE)
@XmlRootElement(name = "instance_cooltimes")
public class InstanceCooltimeData {

	private static final Logger log = LoggerFactory.getLogger(InstanceCooltimeData.class);
	
	@XmlElement(name = "instance_cooltime", required = true)
	protected List<InstanceCooltime> instanceCooltime;

	private Map<Integer, InstanceCooltime> instanceCooltimes = new HashMap<>();
	private Map<Integer, Integer> syncIdToMapId = new HashMap<>();
	/**
	 * @param u
	 * @param parent
	 */
	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (InstanceCooltime tmp : instanceCooltime) {
			instanceCooltimes.put(tmp.getWorldId(), tmp);
			syncIdToMapId.put(tmp.getSyncId(), tmp.getWorldId());
		}
		instanceCooltime.clear();
	}

	/**
	 * @param worldId
	 * @return
	 */
	public InstanceCooltime getInstanceCooltimeByWorldId(int worldId) {
		return instanceCooltimes.get(worldId);
	}
	
	public int getInstanceMaxCountByWorldId(int worldId) {
		return instanceCooltimes.get(worldId).getMaxCount() != 0 ? instanceCooltimes.get(worldId).getMaxCount() : 0;
	}
	
	public int getWorldId(int syncId)
	{
		if (!syncIdToMapId.containsKey(syncId))
			return 0;
		return syncIdToMapId.get(syncId);
	}
	
	public long getInstanceEntranceCooltimeById(Player player, int syncId) {
		if (!syncIdToMapId.containsKey(syncId))
			return 0;
		return getInstanceEntranceCooltime(player, syncIdToMapId.get(syncId));
	}

	public long getInstanceEntranceCooltime(Player player, int worldId) {
		int instanceCooldownRate = InstanceService.getInstanceRate(player, worldId);
		long instanceCoolTime = 0;
		InstanceCooltime clt = getInstanceCooltimeByWorldId(worldId);
		if(clt == null) {
			log.warn("Null instance cooltime for world "+worldId+"!");
			return 1440;
		}
			
		if (clt.getMaxCount() == 0)
		   return 0;
		if (clt != null) {
			instanceCoolTime = clt.getEntCoolTime();
			if (clt.getCoolTimeType().isDaily()) {
				DateTime now = DateTime.now();
				DateTime repeatDate = new DateTime(now.getYear(), now.getMonthOfYear(), now.getDayOfMonth(), (int) (instanceCoolTime / 100), 0, 0);
				if (now.isAfter(repeatDate)) {
					repeatDate = repeatDate.plusHours(24);
					instanceCoolTime = repeatDate.getMillis();
				}
				else {
					instanceCoolTime = repeatDate.getMillis();
				}
			}
			else if (clt.getCoolTimeType().isWeekly()) {
				String[] days = clt.getTypeValue().split(",");
				instanceCoolTime = getUpdateHours(days, (int) (instanceCoolTime / 100));
			}
			else {
			   if (instanceCoolTime == 0) //unlimited entrance, no need to store
				  return 0;
				instanceCoolTime = System.currentTimeMillis() + (instanceCoolTime * 60 * 1000);
			}
		}
		if (instanceCooldownRate != 1) {
			instanceCoolTime = System.currentTimeMillis() + ((instanceCoolTime - System.currentTimeMillis()) / instanceCooldownRate);
		}
		return instanceCoolTime;
	}

	private long getUpdateHours(String[] days, int hour) {
		DateTime now = DateTime.now();
		DateTime repeatDate = new DateTime(now.getYear(), now.getMonthOfYear(), now.getDayOfMonth(), hour, 0, 0);
		int curentDay = now.getDayOfWeek();
		for (String name : days) {
			int day = getDay(name);
			if (day < curentDay) {
				continue;
			}
			if (day == curentDay) {
				if (now.isBefore(repeatDate)) {
					return repeatDate.getMillis();
				}
			}
			else {
				repeatDate = repeatDate.plusDays(day - curentDay);
				return repeatDate.getMillis();
			}
		}
		return repeatDate.plusDays((7 - curentDay) + getDay(days[0])).getMillis();
	}

	private int getDay(String day) {
		if (day.equals("Mon")) {
			return 1;
		}
		else if (day.equals("Tue")) {
			return 2;
		}
		else if (day.equals("Wed")) {
			return 3;
		}
		else if (day.equals("Thu")) {
			return 4;
		}
		else if (day.equals("Fri")) {
			return 5;
		}
		else if (day.equals("Sat")) {
			return 6;
		}
		else if (day.equals("Sun")) {
			return 7;
		}
		throw new IllegalArgumentException("Invalid Day: " + day);
	}

	public Integer size() {
		return instanceCooltimes.size();
	}
}
