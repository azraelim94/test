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

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.configs.main.RewardsConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamMember;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class TeamKillerSerisService {

	private Map<Integer, Integer> kills = new HashMap<>();
	private List<TemporaryPlayerTeam<? extends TeamMember<Player>>> superKiller = new ArrayList<>();
	private WorldMapInstance instance;
	
	public TeamKillerSerisService(WorldMapInstance instance) {
		this.instance = instance;
	}
	
	public void increaseKills(Player killer) {
		if (!killer.isInTeam()) {
			return;
		}
		
		if(!this.kills.containsKey(killer.getCurrentTeam().getObjectId()))
			this.kills.put(killer.getCurrentTeam().getObjectId(), 0);
		int oldKills = this.kills.get(killer.getCurrentTeam().getObjectId());
		int newKills = oldKills + 1;
		this.kills.put(killer.getCurrentTeam().getObjectId(), newKills);
		checkSeria(killer);
	}
	
	public void resetKills(Player player) {
		if (!player.isInTeam()) {
			return;
		}
		
		if (this.kills.containsKey(player.getCurrentTeam().getObjectId())) {
			this.kills.remove(player.getCurrentTeam().getObjectId());
		}
		if (this.superKiller.contains(player.getCurrentTeam())) {
			this.superKiller.remove(player.getCurrentTeam());
		}
	}
	
	public int getKills(TemporaryPlayerTeam<? extends TeamMember<Player>> team) {
		return kills.get(team.getObjectId());
	}
	
	//killer - кто убил киллера супер
	public void killedSuperKiller(Player killer, Player died) { 
		if (!killer.isInTeam() || !died.isInTeam()) {
			return;
		}
		
		if (!this.superKiller.contains(died.getCurrentTeam())) {
			return;
		}
		resetKills(died);
		for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
			if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
				continue;
			ItemService.addItem(m, 186000177, getCount(m, 30));
			AbyssPointsService.getInstance().increase(m, getCount(m, 30000));
			GloryPointsService.getInstance().increase(m, getCount(m, 30));
		}
		String[] args = {killer.getName(), died.getName()};
		sendInstanceNoticeKill(100018, 2, args);
	}
	
	private void checkSeria(Player killer) {
		if (!killer.isInTeam()) {
			return;
		}
		
		int kills = getKills(killer.getCurrentTeam());
		String[] args = {killer.getCurrentTeam().getLeader().getName()};
		switch(kills) {
			case 5:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 5));
					AbyssPointsService.getInstance().increase(m, getCount(m, 5000));
				}
				sendInstanceNoticeKill(100010, 1, args);
				break;
			case 10:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 10));
					AbyssPointsService.getInstance().increase(m, getCount(m, 10000));
					GloryPointsService.getInstance().increase(m, getCount(m, 10));
				}
				sendInstanceNoticeKill(100011, 1, args);
				break;
			case 20:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 20));
					AbyssPointsService.getInstance().increase(m, getCount(m, 20000));
					GloryPointsService.getInstance().increase(m, getCount(m, 20));
				}
				sendInstanceNoticeKill(100012, 1, args);
				break;
			case 30:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 20));
					AbyssPointsService.getInstance().increase(m, getCount(m, 20000));
					GloryPointsService.getInstance().increase(m, getCount(m, 20));
				}
				sendInstanceNoticeKill(100013, 1, args);
				break;
			case 40:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 30));
					AbyssPointsService.getInstance().increase(m, getCount(m, 30000));
					GloryPointsService.getInstance().increase(m, getCount(m, 30));
				}
				sendInstanceNoticeKill(100014, 1, args);
				this.superKiller.add(killer.getCurrentTeam());
				break;
			case 50:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 30));
					AbyssPointsService.getInstance().increase(m, getCount(m, 30000));
					GloryPointsService.getInstance().increase(m, getCount(m, 30));
				}
				sendInstanceNoticeKill(100015, 1, args);
				break;
			case 80:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 30));
					AbyssPointsService.getInstance().increase(m, getCount(m, 30000));
					GloryPointsService.getInstance().increase(m, getCount(m, 30));
				}
				sendInstanceNoticeKill(100016, 1, args);
				break;
			case 100:
				for (Player m : killer.getCurrentTeam().getOnlineMembers()) {
					if (!MathUtil.isIn3dRange(killer, m, GroupConfig.GROUP_MAX_DISTANCE))
						continue;
					ItemService.addItem(m, 186000177, getCount(m, 30));
					AbyssPointsService.getInstance().increase(m, getCount(m, 30000));
					GloryPointsService.getInstance().increase(m, getCount(m, 30));
				}
				sendInstanceNoticeKill(100017, 1, args);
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
