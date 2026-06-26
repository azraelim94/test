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

import org.lightning.digital.game.configs.main.RewardsConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class KillerSerisService {

	private Map<Integer, Integer> kills = new HashMap<>();
	private List<Player> superKiller = new ArrayList<>();
	private WorldMapInstance instance;
	
	public KillerSerisService(WorldMapInstance instance) {
		this.instance = instance;
	}
	
	public void increaseKills(Player player) {
		if (player.isInTeam()) {
			return;
		}
		
		if(!this.kills.containsKey(player.getObjectId()))
			this.kills.put(player.getObjectId(), 0);
		int oldKills = this.kills.get(player.getObjectId());
		int newKills = oldKills + 1;
		this.kills.put(player.getObjectId(), newKills);
		checkSeria(player);
	}
	
	public void resetKills(Player player) {
		if (this.kills.containsKey(player.getObjectId())) {
			this.kills.remove(player.getObjectId());
		}
		if (this.superKiller.contains(player)) {
			this.superKiller.remove(player);
		}
	}
	
	public int getKills(Player player) {
		return kills.get(player.getObjectId());
	}
	
	//killer - кто убил киллера супер
	public void killedSuperKiller(Player killer, Player died) { 
		if (!this.superKiller.contains(died)) {
			return;
		}
		resetKills(died);
		ItemService.addItem(killer, 186000177, getCount(killer, 30));
		AbyssPointsService.getInstance().increase(killer, getCount(killer, 30000));
		GloryPointsService.getInstance().increase(killer, getCount(killer, 30));
		String[] args = {killer.getName(), died.getName()};
		sendInstanceNoticeKill(100009, 2, args);
	}
	
	private void checkSeria(Player killer) {
		int kills = getKills(killer);
		String[] args = {killer.getName()};
		switch(kills) {
			case 5:
				ItemService.addItem(killer, 186000177, getCount(killer, 5));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 5000));
				sendInstanceNoticeKill(100002, 1, args);
				break;
			case 10:
				ItemService.addItem(killer, 186000177, getCount(killer, 10));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 10000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 10));
				sendInstanceNoticeKill(100003, 1, args);
				break;
			case 20:
				ItemService.addItem(killer, 186000177, getCount(killer, 20));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 20000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 20));
				sendInstanceNoticeKill(100004, 1, args);
				break;
			case 30:
				ItemService.addItem(killer, 186000177, getCount(killer, 20));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 20000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 20));
				sendInstanceNoticeKill(100005, 1, args);
				this.superKiller.add(killer);
				break;
			case 50:
				ItemService.addItem(killer, 186000177, getCount(killer, 30));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 30000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 30));
				sendInstanceNoticeKill(100006, 1, args);
				break;
			case 80:
				ItemService.addItem(killer, 186000177, getCount(killer, 30));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 30000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 30));
				sendInstanceNoticeKill(100007, 1, args);
				break;
			case 100:
				ItemService.addItem(killer, 186000177, getCount(killer, 30));
				AbyssPointsService.getInstance().increase(killer, getCount(killer, 30000));
				GloryPointsService.getInstance().increase(killer, getCount(killer, 30));
				sendInstanceNoticeKill(100008, 1, args);
				resetKills(killer);
				break;
		}
	}

	public WorldMapInstance getInstance() {
		return instance;
	}
	
	private void sendInstanceNoticeKill(int translationId, int argsCount, String[] args) {
		for (Player player : instance.getPlayersInside()) {
			TranslationService.getInstance().sendFormtTranslationMessage(player, translationId, argsCount, args);
		}
	}
	
	private static int getCount(Player player, int base) {
		if (player.isPremium()) {
			if (RewardsConfig.ENABLE_PREMONIUM_EVENT_BONUS)
				return Math.round(base * RewardsConfig.RATE_PREMONIUM_EVENT_BONUS);
			else
				return base;
		}
		else {
			if (RewardsConfig.ENABLE_EVENT_BONUS)
				return Math.round(base * RewardsConfig.RATE_EVENT_BONUS);
			else
				return base;
		}
	}	
}
