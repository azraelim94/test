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
package org.lightning.digital.game.services.points;

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.GamePoints;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.abyss.AbyssSkillService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 * @author WeRn
 *
 */
public class GloryPointsService implements GamePoints {

	public GloryPointsService() {
		LoggerManager.info("[AbyssPointsService]: Load service.", LoggerType.CONSOLE);
	}
	
	@Override
	public void increase(Player player, int value) {
		if (player == null)
			return;
		value *= player.getRates().getGlobalGpRate();
		AbyssRankEnum oldAbyssRank = player.getAbyssRank().getRank();
		player.getAbyssRank().addAGp(0, value);
		AbyssRankEnum newAbyssRank = player.getAbyssRank().getRank();
		checkRankChanged(player, oldAbyssRank, newAbyssRank);
		PacketSendUtility.sendPacket(player, new SM_ABYSS_RANK(player.getAbyssRank()));
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_GLORY_POINT_GAIN(value));
	}

	@Override
	public void decrease(Player player, int value) {
		if (player == null)
			return;
		AbyssRankEnum oldAbyssRank = player.getAbyssRank().getRank();
		player.getAbyssRank().addAGp(0, value * -1);
		AbyssRankEnum newAbyssRank = player.getAbyssRank().getRank();
		checkRankChanged(player, oldAbyssRank, newAbyssRank);
		PacketSendUtility.sendPacket(player, new SM_ABYSS_RANK(player.getAbyssRank()));
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LOSS_OF_GLORY_POINTS(value));
	}

	@Override
	public void log() {
	}

	@Override
	public int getPoints(Player player) {
		return player.getAbyssRank().getGp();
	}
	
	public void checkRankChanged(Player player, AbyssRankEnum oldAbyssRank, AbyssRankEnum newAbyssRank) {
		if (oldAbyssRank == newAbyssRank) {
			return;
		}
		PacketSendUtility.broadcastPacketAndReceive(player, new SM_ABYSS_RANK_UPDATE(0, player));
		player.getEquipment().checkRankLimitItems();
		AbyssSkillService.updateSkills(player);
	}
	
	private static final GloryPointsService instance = new GloryPointsService();
	
	public static GloryPointsService getInstance() {
		return instance;
	}
}
