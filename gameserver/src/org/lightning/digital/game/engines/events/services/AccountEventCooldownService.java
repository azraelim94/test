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

import org.lightning.digital.game.configs.main.CooldownConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AccountEventCooldownsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.models.AccountEventCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;

/**
 * @author WeRn
 *
 */
public class AccountEventCooldownService {
	
	private static final Logger log = LoggerFactory.getLogger(AccountEventCooldownService.class);
	
	public AccountEventCooldownService() {
		log.info("[AccountEventCooldownService]: load service.");
		removeDailyCooldown();
	}
	
	public boolean isCooldownEvent(Player player, int eventId) {
		if (player.getAccountEventCooldown() == null || !player.getAccountEventCooldown().containsKey(eventId)) {
			return false;
		}
		
		AccountEventCooldown cooldown = player.getAccountEventCooldown().get(eventId);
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
		if (player.getAccountEventCooldown() == null || !player.getAccountEventCooldown().containsKey(eventId))
			return 0;
		AccountEventCooldown cooldown = player.getAccountEventCooldown().get(eventId);

		if (cooldown.getReuseTime() < System.currentTimeMillis()) {
			removeEventCoolDown(player, eventId);
			return 0;
		}
		return cooldown.getReuseTime();
	}

	public AccountEventCooldown getEventCooldown(Player player, int eventID) {
		if (player.getAccountEventCooldown() == null || !player.getAccountEventCooldown().containsKey(eventID))
			return null;
		return player.getAccountEventCooldown().get(eventID);
	}

	public Map<Integer, AccountEventCooldown> getEventCoolDowns(Player player) {
		return player.getAccountEventCooldown();
	}

	public void addEventCooldown(Player player, int eventId, long useDelay) {
		if (player.getAccountEventCooldown().containsKey(eventId)) {
			AccountEventCooldown cooldown = player.getAccountEventCooldown().get(eventId);
			cooldown.increaseEnterCount();
			getDAO().updateEnterCount(player, cooldown.getEventId());
		}
		else {
			getDAO().create(player, eventId, useDelay, 1);
			AccountEventCooldown cooldown = new AccountEventCooldown(player.getObjectId(), eventId, useDelay, 1);
			player.setNewAccountEventCooldown(eventId, cooldown);
		}
	}

	public void removeEventCoolDown(Player player, int eventId) {
		if (player.getAccountEventCooldown() == null || !player.getAccountEventCooldown().containsKey(eventId)) {
			return;
		}
		AccountEventCooldown cooldown = player.getAccountEventCooldown().get(eventId);
		getDAO().delete(player, cooldown.getEventId());
		player.getAccountEventCooldown().remove(eventId);
	}
	
	public void removeDailyCooldown() {
		if (!CooldownConfig.REMOVE_COOLDOWN_CRON_ENABLE) {
			return;
		}
		log.info("[AccountEventCooldownService]: load DAILY delete task.");
		CronService.getInstance().schedule(() -> {
			getDAO().deleteDailyCooldown();
			World.getInstance().doOnAllPlayers((Player) -> {
				Player.getEventPortalCooldown().remove(8000);
				Player.getEventPortalCooldown().remove(8001);
				Player.getEventPortalCooldown().remove(8002);
				Player.getEventPortalCooldown().remove(8003);
				Player.getEventPortalCooldown().remove(8004);
			});
		}, CooldownConfig.REMOVE_COOLDOWN_CRON);
	}
	
	private AccountEventCooldownsDAO  getDAO() {
		return MySQLDataBaseLoader.get(AccountEventCooldownsDAO.class);
	}
	
	public static final AccountEventCooldownService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final AccountEventCooldownService instance = new AccountEventCooldownService();
	}
}
