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
import java.util.List;

import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamMember;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class EventDetailsService {

	private WorldMapInstance instance;
	private CustomEvent eventTemplate;
	private List<Player> pc = new ArrayList<>();
	private List<TemporaryPlayerTeam<? extends TeamMember<Player>>> pg = new ArrayList<>();

	public EventDetailsService(WorldMapInstance instance, CustomEvent eventTemplate) {
		this.instance = instance;
		this.eventTemplate = eventTemplate;
	}

	public WorldMapInstance getInstance() {
		return instance;
	}

	public CustomEvent getEventTemplate() {
		return eventTemplate;
	}
	
	public List<Player> getPc() {
		return pc;
	}

	public void addPC(Player player) {
		if (!pc.contains(player)) {
			this.pc.add(player);
		}
	}
	
	public List<TemporaryPlayerTeam<? extends TeamMember<Player>>> getPg(){
		return pg;
	}
	
	public void addPG(TemporaryPlayerTeam<? extends TeamMember<Player>> playerGroup) {
		if (!pg.contains(playerGroup)) {
			this.pg.add(playerGroup);
		}
	}
	
	/**
	 * Solo details for event 1x1
	 * @param player
	 */
	public void sendDetails() {
		if (pc.size() == 2) {
			TranslationService.getInstance().sendColorMessageOnCenter(pc.get(0), Color.INFO, "Ваш противник: " + pc.get(1).getPlayerClass().toString() + ".");
			TranslationService.getInstance().sendColorMessageOnCenter(pc.get(1), Color.INFO, "Ваш противник: " + pc.get(0).getPlayerClass().toString() + ".");
		}
	}
	
	public void sendDetailsGroup() {
		if (pg.size() == 2) {
			for (Player members1 : pg.get(0).getOnlineMembers()) {
				StringBuilder sb1 = new StringBuilder();
				sb1.append("Ваши противники: ");
				for (Player eMember1 : pg.get(1).getOnlineMembers()) {
					if (pg.get(1).getOnlineMembers().size() - 1 == 0)
						sb1.append(eMember1.getPlayerClass().toString() + ".");
					else {
						sb1.append(eMember1.getPlayerClass().toString() + ", ");
					}
				}
				TranslationService.getInstance().sendColorMessageOnCenter(members1, Color.INFO, sb1.toString());
			}
			for (Player members2 : pg.get(1).getOnlineMembers()) {
				StringBuilder sb2 = new StringBuilder();
				sb2.append("Ваши противники: ");
				for (Player eMember2 : pg.get(0).getOnlineMembers()) {
					if (pg.get(0).getOnlineMembers().size() - 1 == 0)
						sb2.append(eMember2.getPlayerClass().toString() + ".");
					else {
						sb2.append(eMember2.getPlayerClass().toString() + ", ");
					}
				}
				TranslationService.getInstance().sendColorMessageOnCenter(members2, Color.INFO, sb2.toString());
			}
		}
	}
}
