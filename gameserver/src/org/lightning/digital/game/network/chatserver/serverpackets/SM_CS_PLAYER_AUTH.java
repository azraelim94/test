/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.chatserver.serverpackets;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.network.chatserver.ChatServerConnection;
import org.lightning.digital.game.network.chatserver.CsServerPacket;

/**
 * @author ATracer
 */
public class SM_CS_PLAYER_AUTH extends CsServerPacket {

	private int playerId;
	private String playerLogin;
	private String nick;
	private int accessLevel;
	private Race race;

	public SM_CS_PLAYER_AUTH(int playerId, String playerLogin, String nick, int accessLevel, Race race) {
		super(0x01);
		this.playerId = playerId;
		this.playerLogin = playerLogin;
		this.nick = nick;
		this.accessLevel = accessLevel;
		this.race = race;
	}

	@Override
	protected void writeImpl(ChatServerConnection con) {
		writeD(playerId);
		writeS(playerLogin);
		writeS(nick);
		writeD(accessLevel);
		writeD(race.getRaceId());
	}
}
