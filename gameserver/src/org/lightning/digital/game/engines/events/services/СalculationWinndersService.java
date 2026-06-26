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
package org.lightning.digital.game.engines.events.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class СalculationWinndersService {
	
	private static final Logger log = LoggerFactory.getLogger(СalculationWinndersService.class);
	private CustomEvent eventTemplate;
	private Map<AionObject, Integer> objects;
	private List<AionObject> winners;
	private List<AionObject> losers;

	public СalculationWinndersService(CustomEvent eventTemplate) {
		this.eventTemplate = eventTemplate;
		this.objects = new HashMap<AionObject, Integer>();
		this.winners = new ArrayList<AionObject>();
		this.losers = new ArrayList<AionObject>();
	}

	public Map<AionObject, Integer> getObjects() {
		return objects;
	}

	public List<AionObject> getAllObjects() {
		List<AionObject> result = new ArrayList<AionObject>();
		for (Entry<AionObject, Integer> e : this.objects.entrySet()) {
			result.add(e.getKey());
		}
		return result;
	}

	public void setObject(AionObject obj) {
		if (!this.objects.containsKey(obj)) {
			this.objects.put(obj, 0);
		}
	}

	public void removeObject(AionObject obj) {
		this.objects.remove(obj);
	}

	public void setPoints(AionObject obj) {
		if (!this.objects.containsKey(obj)) {
			this.objects.put(obj, 0);
		}
		int points = this.objects.get(obj);
		points++;
		this.objects.put(obj, points);
	}
	
	public int getPoints(AionObject obj) {
		if (this.objects.containsKey(obj)) {
			return objects.get(obj);
		}
		else {
			return 0;
		}
	}

	public AionObject computeWinner() {
		AionObject winner = null;
		int points = 0;
		for (Entry<AionObject, Integer> e : this.objects.entrySet()) {
			if (e.getValue() > points) {
				winner = e.getKey();
				points = e.getValue();
			}
		}
		return winner;
	}

	public void rewards() {
		if (this.objects == null) {
			log.warn("The event " + eventTemplate.getEventId() + " does not determine the winner.");
			return;
		}
		for (Entry<AionObject, Integer> e : objects.entrySet()) {
			if (e.getKey().equals(computeWinner())) {
				winners.add(e.getKey());
			} else {
				losers.add(e.getKey());
			}
		}
	}

	public List<AionObject> getWinners() {
		return winners;
	}

	public List<AionObject> getLosers() {
		return losers;
	}

	public void onDestroyService() {
		this.losers.clear();
		this.winners.clear();
		this.objects.clear();
	}
}
