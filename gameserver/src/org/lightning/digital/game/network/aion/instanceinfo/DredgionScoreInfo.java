/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.instanceinfo;

import java.nio.ByteBuffer;
import java.util.List;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.DredgionReward;
import org.lightning.digital.game.model.instance.playerreward.DredgionPlayerReward;
import org.lightning.digital.game.model.instance.playerreward.InstancePlayerReward;

/**
 *
 * @author xTz
 */
public class DredgionScoreInfo extends InstanceScoreInfo {
	
    private final DredgionReward dredgionReward;
    private final List<Player> players;
    private final InstanceScoreType instanceScoreType;
    
    public DredgionScoreInfo(DredgionReward dredgionReward, List<Player> players) {
        this.dredgionReward = dredgionReward;
        this.players = players;
        this.instanceScoreType = dredgionReward.getInstanceScoreType();
    }

    @Override
    public void writeMe(ByteBuffer buf) {
        fillTableWithGroup(buf, Race.ELYOS);
        fillTableWithGroup(buf, Race.ASMODIANS);
        int elyosScore = dredgionReward.getPointsByRace(Race.ELYOS).intValue();
        int asmosScore = dredgionReward.getPointsByRace(Race.ASMODIANS).intValue();
        writeD(buf, instanceScoreType.isEndProgress() ? (asmosScore > elyosScore ? 1 : 0) : 255);
        writeD(buf, elyosScore);
        writeD(buf, asmosScore);
        writeH(buf, 0); // [3.5]
        for (DredgionReward.DredgionRooms dredgionRoom : dredgionReward.getDredgionRooms()) {
            writeC(buf, dredgionRoom.getState());
        }
    }
    private void fillTableWithGroup(ByteBuffer buf, Race race) {
		int count = 0;
		for (Player player : players) {
			if (!race.equals(player.getRace())) {
				continue;
			}
			InstancePlayerReward playerReward = dredgionReward.getPlayerReward(player.getObjectId());
			DredgionPlayerReward dpr = (DredgionPlayerReward) playerReward;
			writeD(buf, playerReward.getOwner()); // playerObjectId
			writeD(buf, player.getAbyssRank().getRank().getId()); // playerRank
			writeD(buf, dpr.getPvPKills()); // pvpKills
			writeD(buf, dpr.getMonsterKills()); // monsterKills
			writeD(buf, dpr.getZoneCaptured()); // captured
			writeD(buf, dpr.getPoints()); // playerScore

			if (instanceScoreType.isEndProgress()) {
				boolean winner = race.equals(dredgionReward.getWinningRace());
				writeD(buf, (winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints()) + (int) (dpr.getPoints() * 1.6f)); // apBonus1
				writeD(buf, (winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints())); // apBonus2
			}
			else {
				writeB(buf, new byte[8]);
			}

			writeC(buf, player.getPlayerClass().getClassId()); // playerClass
			writeC(buf, 0); // unk
			writeS(buf, player.getName(), 54); // playerName
			count++;
		}
		if (count < 6) {
			writeB(buf, new byte[88 * (6 - count)]); // spaces
		}
	}
    
}
