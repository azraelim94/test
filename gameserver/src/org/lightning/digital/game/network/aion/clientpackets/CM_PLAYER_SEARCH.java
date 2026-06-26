/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.configs.administration.DeveloperConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.model.gameobjects.player.FriendList.Status;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_SEARCH;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * Received when a player searches using the social search panel
 * 
 * @author WeRn
 */
public class CM_PLAYER_SEARCH extends AionClientPacket {

	private String name;
	private int region;
	private int classMask;
	private int minLevel;
	private int maxLevel;
	private int lfgOnly;

	public CM_PLAYER_SEARCH(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		name = readS(52);
		if (name != null) {
			name = Util.convertName(name);
		}
		region = readD();
		classMask = readD();
		minLevel = readC();
		maxLevel = readC();
		lfgOnly = readC();
		readC(); // 0x00 in search pane 0x30 in /who?
	}

	@Override
	protected void runImpl() {
		Player activePlayer = getConnection().getActivePlayer();

		Iterator<Player> it = World.getInstance().getPlayersIterator();

		List<Player> matches = new ArrayList<Player>(PlayerConfig.PLAYER_SEARCH_MAX_AMOUNT);

		if (activePlayer.getLevel() < PlayerConfig.PLAYER_SEARCH_MIN_LEVEL) {
			sendPacket(SM_SYSTEM_MESSAGE.STR_CANT_WHO_LEVEL(String.valueOf(PlayerConfig.PLAYER_SEARCH_MIN_LEVEL)));
			return;
		}
		while (it.hasNext() && matches.size() < PlayerConfig.PLAYER_SEARCH_MAX_AMOUNT) {
			Player player = it.next();
			
			if (!player.isSpawned())
				continue;
			else if (player.getFriendList().getStatus() == Status.OFFLINE)
				continue;
			else if (player.getAccessLevel() > DeveloperConfig.SPECIAL_DEVELOPER_ACCESS_LEVEL)
				continue;
			else if (lfgOnly == 1 && !player.isLookingForGroup())
				continue;
			else if (!name.isEmpty() && !player.getName().toLowerCase().contains(name.toLowerCase()))
				continue;
			else if (minLevel != 0xFF && player.getLevel() < minLevel)
				continue;
			else if (maxLevel != 0xFF && player.getLevel() > maxLevel)
				continue;
			else if (classMask > 0 && (player.getPlayerClass().getMask() & classMask) == 0)
				continue;
			else if (region > 0 && player.getActiveRegion().getMapId() != region)
				continue;
			else if (player.getRace() != activePlayer.getRace() && !PlayerConfig.PLAYER_SEARCH_ALL_RACES && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE)
				continue;
			else {
				matches.add(player);
			}
		}

		sendPacket(new SM_PLAYER_SEARCH(matches, region));
	}

}
