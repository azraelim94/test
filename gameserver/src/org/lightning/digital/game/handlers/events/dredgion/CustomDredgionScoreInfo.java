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
package org.lightning.digital.game.handlers.events.dredgion;

import java.nio.ByteBuffer;
import java.util.List;

import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.playerreward.DredgionPlayerReward;
import org.lightning.digital.game.model.instance.playerreward.InstancePlayerReward;
import org.lightning.digital.game.network.aion.instanceinfo.InstanceScoreInfo;

/**
 * @author WeRn
 *
 */
public class CustomDredgionScoreInfo extends InstanceScoreInfo {

    private final CustomDredgionReward dredgionReward;
    private final List<Player> players;
    private final InstanceScoreType instanceScoreType;
    
    public CustomDredgionScoreInfo(CustomDredgionReward dredgionReward, List<Player> players) {
        this.dredgionReward = dredgionReward;
        this.players = players;
        this.instanceScoreType = dredgionReward.getInstanceScoreType();
    }

    @Override
    public void writeMe(ByteBuffer buf) {
        fillTableWithGroup(buf, EventTeam.GREEN);
        fillTableWithGroup(buf, EventTeam.BLUE);
        int redScore = dredgionReward.getPointsByTeam(EventTeam.GREEN).intValue();
        int blueScore = dredgionReward.getPointsByTeam(EventTeam.BLUE).intValue();
        writeD(buf, instanceScoreType.isEndProgress() ? (blueScore > redScore ? 1 : 0) : 255);
        writeD(buf, redScore);
        writeD(buf, blueScore);
        writeH(buf, 0); // [3.5]
        for (CustomDredgionReward.DredgionRooms dredgionRoom : dredgionReward.getDredgionRooms()) {
            writeC(buf, dredgionRoom.getState());
        }
    }
    private void fillTableWithGroup(ByteBuffer buf, EventTeam team) {
		int count = 0;
		for(Player e : players) {
			if (!team.equals(e.getEventSettings().getEventTeam())) {
				continue;
			}
			InstancePlayerReward playerReward = dredgionReward.getPlayerReward(e.getObjectId());
			DredgionPlayerReward dpr = (DredgionPlayerReward) playerReward;
			writeD(buf, playerReward.getOwner()); // playerObjectId
			writeD(buf, e.getAbyssRank().getRank().getId()); // playerRank
			writeD(buf, dpr.getPvPKills()); // pvpKills
			writeD(buf, dpr.getMonsterKills()); // monsterKills
			writeD(buf, dpr.getZoneCaptured()); // captured
			writeD(buf, dpr.getPoints()); // playerScore

			if (instanceScoreType.isEndProgress()) {
				boolean winner = team.equals(dredgionReward.getWinningTeam());
				writeD(buf, (winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints()) + (int) (dpr.getPoints() * 1.6f)); // apBonus1
				writeD(buf, (winner ? dredgionReward.getWinnerPoints() : dredgionReward.getLooserPoints())); // apBonus2
			}
			else {
				writeB(buf, new byte[8]);
			}

			writeC(buf, e.getPlayerClass().getClassId()); // playerClass
			writeC(buf, 0); // unk
			writeS(buf, e.getName(), 54); // playerName
			count++;
		}

		if (count < 6) {
			writeB(buf, new byte[88 * (6 - count)]); // spaces
		}
	}
}
