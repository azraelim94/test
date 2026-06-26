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

import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.EventPortalCooldownsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.models.EventPortalCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class EventCooldownListService {
	
	private static final Logger log = LoggerFactory.getLogger(EventCooldownListService.class);
	
	public EventCooldownListService() {
		log.info("[EventCooldownListService]: load service.");
	}
	
	public boolean isCooldownEvent(Player player, int eventId) {
		if (player.getEventPortalCooldown() == null || !player.getEventPortalCooldown().containsKey(eventId)) {
			return false;
		}
		
		EventPortalCooldown cooldown = player.getEventPortalCooldown().get(eventId);
		if (cooldown == null) {
			return false;
		}
		
		if (cooldown.getReuseTime() < System.currentTimeMillis()) {
			removeEventCoolDown(player, eventId);
			return false;
		}
		
		if (player.isPremium() && cooldown.getEnterCount() < DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(eventId).getCooldownSettings().getPremiumEnterCount())
			return false;
		
		 if (!player.isPremium() && cooldown.getEnterCount() < DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(eventId).getCooldownSettings().getMaxEnterCount())
			 return false;
		 return true;
	}

	public long getEventCooldownTime(Player player, int eventId) {
		if (player.getEventPortalCooldown() == null || !player.getEventPortalCooldown().containsKey(eventId))
			return 0;
		EventPortalCooldown cooldown = player.getEventPortalCooldown().get(eventId);

		if (cooldown.getReuseTime() < System.currentTimeMillis()) {
			removeEventCoolDown(player, eventId);
			return 0;
		}
		return cooldown.getReuseTime();
	}

	public EventPortalCooldown getEventCooldown(Player player, int eventID) {
		if (player.getEventPortalCooldown() == null || !player.getEventPortalCooldown().containsKey(eventID))
			return null;
		return player.getEventPortalCooldown().get(eventID);
	}

	public Map<Integer, EventPortalCooldown> getEventCoolDowns(Player player) {
		return player.getEventPortalCooldown();
	}

	public void addEventCooldown(Player player, int eventId, long useDelay) {
		if (player.getEventPortalCooldown().containsKey(eventId)) {
			EventPortalCooldown cooldown = player.getEventPortalCooldown().get(eventId);
			cooldown.increaseEnterCount();
			getDAO().updateEnterCount(player, cooldown.getEventId());
		}
		else {
			getDAO().create(player, eventId, useDelay, 1);
			EventPortalCooldown cooldown = new EventPortalCooldown(player.getObjectId(), eventId, useDelay, 1);
			player.setNewEventPortalCooldown(eventId, cooldown);
		}
	}

	public void removeEventCoolDown(Player player, int eventId) {
		if (player.getEventPortalCooldown() == null || !player.getEventPortalCooldown().containsKey(eventId)) {
			return;
		}
		EventPortalCooldown cooldown = player.getEventPortalCooldown().get(eventId);
		getDAO().delete(player, cooldown.getEventId());
		player.getEventPortalCooldown().remove(eventId);
	}
	
	private EventPortalCooldownsDAO  getDAO() {
		return MySQLDataBaseLoader.get(EventPortalCooldownsDAO.class);
	}
	
	public static final EventCooldownListService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final EventCooldownListService instance = new EventCooldownListService();
	}
}
