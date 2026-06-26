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
package org.lightning.digital.game.handlers.playerCommand;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.LegionDAO;
import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.NameRestrictionService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("rename_legion")
public class RenameLegionPlayerCommanHandler extends GeneralPlayerCommandHandler {

	private static final String SYNTAX = "Syntax: .rename_legion <NewName>";
	
	@Override
	public void execute(Player player, String... params) {
		try {
			if(params.length < 1) {
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}
			String newName = params[0];
			if (!player.isLegionMember()) {
				PacketSendUtility.sendMessage(player, "You are not legion member.");
				return;
			}
			if (!LegionService.getInstance().isValidName(newName)) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400152));
				return;
			}
			if (NameRestrictionService.isForbiddenWord(newName)) {
				PacketSendUtility.sendMessage(player, "You are trying to use a forbidden name. Choose another one!");
				return;
			}
			if (MySQLDataBaseLoader.get(LegionDAO.class).isNameUsed(newName)) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400156));
				return;
			}
			if (player.getLegion().getLegionName().equals(newName)) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400154));
				return;
			}
			if(LegionService.getInstance().getLegionBGeneral(player.getLegion().getLegionId()) != player.getObjectId()) {
				PacketSendUtility.sendMessage(player, "Only Brigade General could rename legion.");
				return;
			}
			if (player.getInventory().getItemCountByItemId(186000177) < 5000) {
				TranslationService.getInstance().sendMessage(player, "Нехватает Монет.", "Not enough Coins.");
				return;
			}
			LegionService.getInstance().setLegionName(player.getLegion(), newName, true);
			player.getInventory().decreaseByItemId(186000177, 5000);
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
