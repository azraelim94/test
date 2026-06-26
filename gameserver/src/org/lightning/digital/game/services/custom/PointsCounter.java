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
package org.lightning.digital.game.services.custom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.aionemu.commons.utils.GenericValidator;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;


/**
 * @author ViAl
 *
 */
public class PointsCounter {
	
	private String name;
	private Map<Integer, AtomicLong> counter = new ConcurrentHashMap<Integer, AtomicLong>();
	
	public PointsCounter() {
		this("PointsCounter");
	}
	
	public PointsCounter(String name) {
		this.name = name;
	}
	
	public String getName() {
		return this.name;
	}
	
	public void addPoints(int entryId, int points) {
		if(points > 0) {
			if(this.counter.containsKey(entryId))
				this.counter.get(entryId).addAndGet(points);
			else {
				this.counter.put(entryId, new AtomicLong(points));
			}
		}
	}
	
	public long getPoints(int entryId) {
		if(this.counter.containsKey(entryId))
			return this.counter.get(entryId).get();
		else
			return 0;
	}
	
	public Map<Integer, Long> getOrderedCounterMap(Map<Integer, AtomicLong> map) {
		if (GenericValidator.isBlankOrNull(map)) {
			return Collections.emptyMap();
		}

		LinkedList<Map.Entry<Integer, AtomicLong>> tempList = Lists.newLinkedList(map.entrySet());
		Collections.sort(tempList, new Comparator<Map.Entry<Integer, AtomicLong>>() {
			@Override
			public int compare(Map.Entry<Integer, AtomicLong> o1, Map.Entry<Integer, AtomicLong> o2) {
				return new Long(o2.getValue().get()).compareTo(o1.getValue().get());
			}
		});

		Map<Integer, Long> result = Maps.newLinkedHashMap();
		for (Map.Entry<Integer, AtomicLong> entry : tempList) {
			if (entry.getValue().get() > 0) {
				result.put(entry.getKey(), entry.getValue().get());
			}
		}
		return result;
	}
	
	public List<Integer> getTopEntries() {
		return Lists.newArrayList(getOrderedCounterMap(counter).keySet());
	}
	
	public List<Integer> getTopEntries(int playersNumber) {
		ArrayList<Integer> players = Lists.newArrayList(getOrderedCounterMap(counter).keySet());
		if(players.size() >= playersNumber)
			return players.subList(0, playersNumber);
		else
			return players;
	}
	
	public void clear() {
		this.counter.clear();
		
	}

	public Map<Integer, AtomicLong> getCounter() {
		return counter;
	}

}
