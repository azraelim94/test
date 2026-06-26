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

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.GamePoints;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEGION_EDIT;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.abyss.AbyssSkillService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 * @author WeRn
 *
 */
public class AbyssPointsService implements GamePoints {
	
	private static final Set<AddAPGlobalCallback> apCallbacks = Collections.synchronizedSet(new HashSet<AddAPGlobalCallback>());
	
	public AbyssPointsService() {
		LoggerManager.info("[AbyssPointsService]: Load service.", LoggerType.CONSOLE);
	}

	@Override
	public void increase(Player player, int value) {
		if (player == null)
			return;
		value *= player.getRates().getGlobalApRate();
		AbyssRankEnum oldAbyssRank = player.getAbyssRank().getRank();
		player.getAbyssRank().addAGp(value, 0);
		AbyssRankEnum newAbyssRank = player.getAbyssRank().getRank();
		checkRankChanged(player, oldAbyssRank, newAbyssRank);
		PacketSendUtility.sendPacket(player, new SM_ABYSS_RANK(player.getAbyssRank()));
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_COMBAT_MY_ABYSS_POINT_GAIN(value));
		
		if (player.isLegionMember()) {
			player.getLegion().addContributionPoints(value);
			PacketSendUtility.broadcastPacketToLegion(player.getLegion(), new SM_LEGION_EDIT(0x03, player.getLegion()));
		}
	}

	@Override
	public void decrease(Player player, int value) {
		if (player == null)
			return;
		AbyssRankEnum oldAbyssRank = player.getAbyssRank().getRank();
		player.getAbyssRank().addAGp(value * -1, 0);
		AbyssRankEnum newAbyssRank = player.getAbyssRank().getRank();
		checkRankChanged(player, oldAbyssRank, newAbyssRank);
		PacketSendUtility.sendPacket(player, new SM_ABYSS_RANK(player.getAbyssRank()));
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LOSS_OF_ABYSS_POINTS(value));
	}

	@Override
	public void log() {
	}
	
	@Override
	public int getPoints(Player player) {
		return player.getAbyssRank().getAp();
	}

	public void checkRankChanged(Player player, AbyssRankEnum oldAbyssRank, AbyssRankEnum newAbyssRank) {
		if (oldAbyssRank == newAbyssRank) {
			return;
		}
		PacketSendUtility.broadcastPacketAndReceive(player, new SM_ABYSS_RANK_UPDATE(0, player));
		player.getEquipment().checkRankLimitItems();
		AbyssSkillService.updateSkills(player);
	}
	
    public void addAp(Player player, VisibleObject obj, int value) {
    	increase(player, value);
    	apCallbacks.stream().forEach(cb -> cb.afterCall(player, obj, value));
    }
    
    public static Set<AddAPGlobalCallback> getApCallbacks() {
    	return apCallbacks;
 	}
	
    public abstract static class AddAPGlobalCallback {
    	
        public void afterCall(Player player, VisibleObject creature, int abyssPoints) {
            if (creature instanceof Player)
                onAbyssPointsAdded(player, abyssPoints);
            else if (creature instanceof SiegeNpc) {
                if (!((SiegeNpc) creature).getSpawn().isPeace()) {
                    onAbyssPointsAdded(player, abyssPoints);
                }
            }
        }
        
        public abstract void onAbyssPointsAdded(Player player, int abyssPoints);
    }
    
	private static final AbyssPointsService instance = new AbyssPointsService();
	
	public static AbyssPointsService getInstance() {
		return instance;
	}
}
