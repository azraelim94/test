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

import org.lightning.digital.game.engines.events.models.EntryType;
import org.lightning.digital.game.engines.events.models.TeleportType;
import org.lightning.digital.game.model.PlayerClass;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name="registration_properties")
public class RegistrationProperties {
	
	@XmlAttribute(name = "entry_type")
	private EntryType entryType;
	
	@XmlAttribute(name = "teleport_type")
	private TeleportType teleportType = TeleportType.NORMAL;
	
	@XmlAttribute(name = "players_required")
	private int playersRequired;
	@XmlAttribute(name = "player_team_size")
	private int playerTeamSize;
	@XmlAttribute(name = "teams_required")
	private int teamsRequired;
	@XmlAttribute(name = "max_players_required")
	private boolean maxPlayersRequired;
	@XmlAttribute(name = "remove_group")
	private boolean removeGroup;
	@XmlAttribute(name = "start_delay")
	private int startDelay;
	@XmlAttribute(name = "spawn_personal_registrator")
	private boolean spawnPersonalRegistrator;
	@XmlAttribute(name = "spawn_common_registrator")
	private boolean spawnCommonRegistrator;
	@XmlAttribute(name = "toll_price")
	private int tollPrice;
	@XmlAttribute(name = "asmo_players_size")
	private int asmoPlayersSize;
	@XmlAttribute(name = "ely_players_size")
	private int elyPlayersSize;
	@XmlAttribute(name = "race_balance_value")
	private int raceBalanceValue;
	@XmlAttribute(name = "close_other_events", required = false)
	private boolean closeOtherEvents = false;
	@XmlAttribute(name = "is_noob_event")
	private boolean isNoobEvent = false;
	@XmlAttribute(name = "no_noob_player")
	public boolean noNoobPlayer = false;
	@XmlAttribute(name = "required_item_id")
	private int requiredItemId;
	@XmlAttribute(name = "no_same_classes")
	public boolean noSameClasses = false;
	@XmlAttribute(name = "no_same_classes_custom")
	public boolean noSameClassesCustom = false;
	@XmlAttribute(name = "no_same_professions")
	public boolean noSameProfessions = false;
	@XmlAttribute(name = "min_level")
	private int minLevel = 1;
	@XmlAttribute(name = "max_level")
	private int maxLevel = 100;
	@XmlAttribute(name = "unique_classes")
	public String uClasses;
	@XmlTransient
	private PlayerClass[] uniqueClasses;
	@XmlAttribute(name = "global_announce")
	public boolean globalAnnounce = true;

	
	public EntryType getEntryType() {
		return entryType;
	}
	
	public TeleportType getTeleportType() {
		return teleportType;
	}
	
	public int getPlayersRequired() {
		return playersRequired;
	}
	
	public int getTeamsRequired() {
		return teamsRequired;
	}

	public boolean isMaxPlayersRequired() {
		return maxPlayersRequired;
	}

	
	public boolean isRemoveGroup() {
		return removeGroup;
	}

	public int getStartDelay() {
		return startDelay;
	}

	public boolean isSpawnPersonalRegistrator() {
		return spawnPersonalRegistrator;
	}

	
	public boolean isSpawnCommonRegistrator() {
		return spawnCommonRegistrator;
	}

	public int getTollPrice() {
		return tollPrice;
	}

	public boolean isCloseOtherEvents() {
		return closeOtherEvents;
	}

	public int getAsmoPlayersSize() {
		return asmoPlayersSize;
	}
	
	public int getElyPlayersSize() {
		return elyPlayersSize;
	}

	public int getRaceBalanceValue() {
		return raceBalanceValue;
	}

	public int getPlayerTeamSize() {
		return playerTeamSize;
	}
	
	public boolean isNoobEvent() {
		return isNoobEvent;
	}

	public boolean isNoNoobPlayer() {
		return noNoobPlayer;
	}
	
	public boolean isNoSameClasses() {
		return noSameClasses;
	}
	
	public boolean isNoSameClassesCustom() {
		return noSameClassesCustom;
	}
	
	public boolean isNoSameProfessions() {
		return noSameProfessions;
	}

	public int getMinLevel() {
		return minLevel;
	}

	public int getMaxLevel() {
		return maxLevel;
	}

	public int getRequiredItemId() {
		return requiredItemId;
	}
	
	public boolean freeTeamsSize() {
		return teamsRequired == 0;
	}
	
	public PlayerClass[] getUniqueClasses() {
		return uniqueClasses;
	}

	public void setUniqueClasses(PlayerClass[] uniqueClasses) {
		this.uniqueClasses = uniqueClasses;
	}

	public boolean isGlobalAnnounce() {
		return globalAnnounce;
	}
}
