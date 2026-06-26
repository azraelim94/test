/**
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
package org.lightning.digital.game.network.aion.serverpackets;

import java.time.LocalDateTime;
import java.util.TimeZone;

import org.lightning.digital.game.GameServer;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.ChatService;
import org.lightning.digital.game.services.EventClientService;

/**
 * @author WeRn
 */
public class SM_VERSION_CHECK extends AionServerPacket {

	private int SERVER_VERSION = 207;
	private boolean SERVER_VERSION_ERROR = false;
	
	private int version;
	private int characterFactionsMode;
	private int characterCreateMode;
	private int characterLimitCount;
	private int gameServerId;
	private int countryCode;
	private int characterReentryTime;
	private byte[] chatServerIp;
	private int chatServerPort;
	private int eventDecorationId;

	public SM_VERSION_CHECK(int version) {
		this.version = version;
		this.characterLimitCount = GSConfig.CHARACTER_LIMIT_COUNT;
		this.characterFactionsMode = GSConfig.CHARACTER_FACTION_LIMITATION_MODE * 0x04;
		this.characterCreateMode = GSConfig.CHARACTER_CREATION_MODE;
		this.gameServerId = NetworkConfig.GAMESERVER_ID;
		this.countryCode = GSConfig.SERVER_COUNTRY_CODE;
		this.characterReentryTime = GSConfig.CHARACTER_REENTRY_TIME;
		this.chatServerIp = ChatService.getIp();
		this.chatServerPort = ChatService.getPort();
		this.eventDecorationId = EventClientService.getInstance().getEventType().getId();
		if (this.version < SERVER_VERSION) { this.SERVER_VERSION_ERROR = true; }
	}
	
	@Override
	protected void writeImpl(AionConnection con) {
		writeC(SERVER_VERSION_ERROR ? 0x02 : 0x00);
		if (SERVER_VERSION_ERROR)
			return;
		
		writeC(gameServerId);
		writeD(150602);// start year month day
		writeD(150326);// start year month day
		writeD(0x00);// spacing
		writeD(150317);// year month day
		writeD(1434597890);// start server time in mili
		writeC(0x00);// unk
		writeC(countryCode);// country code;
		writeC(0x00);// unk

		int serverMode = (characterLimitCount * 0x10) | characterFactionsMode;

		if (GSConfig.ENABLE_RATIO_LIMITATION) {
			if (GameServer.getCountFor(Race.ELYOS)
					+ GameServer.getCountFor(Race.ASMODIANS) > GSConfig.RATIO_HIGH_PLAYER_COUNT_DISABLING)
				writeC(serverMode | 0x0C);
			else if (GameServer.getRatiosFor(Race.ELYOS) > GSConfig.RATIO_MIN_VALUE)
				writeC(serverMode | 0x04);
			else if (GameServer.getRatiosFor(Race.ASMODIANS) > GSConfig.RATIO_MIN_VALUE)
				writeC(serverMode | 0x08);
			else
				writeC(serverMode);
		} else {
			writeC(serverMode | characterCreateMode);
		}
		writeD((int) LocalDateTime.now().atZone(TimeZone.getTimeZone(GSConfig.TIME_ZONE_ID).toZoneId()).toEpochSecond()); // Server Time
		writeH(350);// unk
		writeH(2561);// unk
		writeH(2561);// unk
		writeH(5140);// unk
		writeH(276);// unk
		writeH(2); // unk
		writeC(characterReentryTime);
		writeC(eventDecorationId);
		writeC(0);// unk
		writeC(0);// unk
		writeD(0 * 65536); // negative server time offset (timeInSeconds * 2^16, accepts only positive // numbers)
		writeC(0);// unk
		writeC(0);// unk
		writeC(4);// unk
		writeC(120);// unk
		writeH(25233);// unk
		writeC(2);// 4.0
		writeC(1);// unk
		writeD(0);// 4.0
		writeD(0);// 4.5
		writeD(68536);// 4.5
		writeC(0);// 4.7
		writeC(1);// 4.7
		writeC(240);// 4.8
		writeC(241);// 4.8
		writeC(255);// 4.8
		writeC(255);// 4.8
		writeC(1);// 4.8
		writeC(1);// 4.8
		writeD(0);// 4.8
		writeD(0);// 4.8
		writeD(0);// 4.8
		writeD(0);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeD(1000);// 4.8
		writeC(0);// 4.8
		writeC(0);// 4.8
		writeC(0);// 4.8
		writeC(0x40);// 4.8
		writeC(0x40);// 4.8
		writeH(0x01);// its loop size
		// for... chat servers?
		{
			writeC(0x00);// spacer
			// if the correct ip is not sent it will not work
			writeB(chatServerIp);
			writeH(chatServerPort);
		}
	}
}
