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


import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.MailDAO;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.CharacterBanInfo;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.PlayerInfo;
import org.lightning.digital.game.services.BrokerService;
import org.lightning.digital.game.services.player.PlayerDeletingService;
import org.lightning.digital.game.services.player.PlayerService;

/**
 * In this packet Server is sending Character List to client.
 * 
 * @author Nemesiss, AEJTester
 */
public class SM_CHARACTER_LIST extends PlayerInfo {

	/**
	 * PlayOk2 - we dont care...
	 */
	private final int playOk2;

	/**
	 * Constructs new <tt>SM_CHARACTER_LIST </tt> packet
	 */
	public SM_CHARACTER_LIST(int playOk2) {
		this.playOk2 = playOk2;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void writeImpl(AionConnection con) {
		writeD(playOk2);
		Account account = con.getAccount();
		writeC(account.size()); // characters count
		
		for (PlayerAccountData playerData : account.getSortedAccountsList()) {
			PlayerCommonData pcd = playerData.getPlayerCommonData();
			CharacterBanInfo cbi = playerData.getCharBanInfo();
			Player player = PlayerService.getPlayer(pcd.getPlayerObjId(), account);
			writePlayerInfo(playerData);
            writeH(0);
            writeH(0);
			writeD(0);
			writeD(0);//4.5
			writeD(0);//4.5
			writeD(0);//4.5
			writeD(0);//4.5
			writeB(new byte[68]);
			writeD(PlayerDeletingService.getInstance().getDeleteTimeIsSeconds(pcd.getPlayerObjId()));  //
            writeH(player.getPlayerSettings().getDisplay()); //display helmet 0 show, 5 dont show , possible bit operation
			writeH(0);
            writeD(0);
            writeD(MySQLDataBaseLoader.get(MailDAO.class).haveUnread(pcd.getPlayerObjId()) ? 1 : 0); // mail
			writeD(0); //unk
			writeD(0); //unk
            writeQ(BrokerService.getInstance().getCollectedMoney(pcd)); // collected money from broker
            writeD(0);
            
            if(cbi != null && cbi.getEnd() > System.currentTimeMillis()/1000){
				//client wants int so let's hope we do not reach long limit with timestamp while this server is used :P
				writeD((int) cbi.getStart()); //startPunishDate
				writeD((int) cbi.getEnd()); //endPunishDate
				writeS(cbi.getReason());
			}
			else {
				writeD(0);
				writeD(0);
				writeH(0);
			}
            writeB(new byte[16]);
		}
	}
}
