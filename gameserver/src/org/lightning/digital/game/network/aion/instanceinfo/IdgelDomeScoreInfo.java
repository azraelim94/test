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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.CustomIdgelDomeReward;
import org.lightning.digital.game.model.instance.playerreward.IdgelDomePlayerReward;

/**
 *
 * @author WeRn
 */
public class IdgelDomeScoreInfo extends InstanceScoreInfo {

	private final CustomIdgelDomeReward idgelDomeReward;
	private final int type;
	private final Integer object;
	private final InstanceScoreType instanceScoreType;
	private List<Player> players = new ArrayList<Player>();

	public IdgelDomeScoreInfo(CustomIdgelDomeReward idgelDomeReward, int type, Integer object) {
		this.idgelDomeReward = idgelDomeReward;
		this.type = type;
		this.object = object;
		this.instanceScoreType = idgelDomeReward.getInstanceScoreType();
	}
	
	public IdgelDomeScoreInfo(CustomIdgelDomeReward idgelDomeReward, int type, Integer object, List<Player> players) {
		this.idgelDomeReward = idgelDomeReward;
		this.type = type;
		this.object = object;
		this.instanceScoreType = idgelDomeReward.getInstanceScoreType();
		this.players = players;
	}

	@Override
	public void writeMe(ByteBuffer buf) {
		writeC(buf, type);

		IdgelDomePlayerReward idgelDomePlayerReward = null;
		switch (type) {
		    case 2: 
		    	InstanceScoreType scoreType = idgelDomeReward.getInstanceScoreType();
	            writeD(buf, scoreType == InstanceScoreType.END_PROGRESS ? 2 : scoreType == InstanceScoreType.START_PROGRESS ? 0 : 0);
	            break;
			case 3:
				idgelDomePlayerReward = idgelDomeReward.getPlayerReward(object);
				writeD(buf, 15);
				writeD(buf, idgelDomePlayerReward.getRemaningTime());
				writeD(buf, idgelDomePlayerReward.getOwner()); // objectId
				writeD(buf, idgelDomePlayerReward.getTeam().equals(EventTeam.GREEN) ? 0 : 1); // elyos 0 asmodians 1 
				break;
			case 4: 
				idgelDomePlayerReward = idgelDomeReward.getPlayerReward(object);
				writeD(buf, 15);
				writeD(buf, idgelDomePlayerReward.getRemaningTime());
				writeD(buf, idgelDomePlayerReward.getOwner()); // objectId 
		        break;
			case 5: // reward
				idgelDomePlayerReward = idgelDomeReward.getPlayerReward(object);
				writeD(buf, 100);// partitipation
		        writeD(buf, idgelDomePlayerReward.getBaseReward());
		        writeD(buf, idgelDomePlayerReward.getBonusReward());
		        writeD(buf, idgelDomePlayerReward.getGloryPoints());
		        writeD(buf, 0);// bonus gp
		        writeD(buf, idgelDomePlayerReward.getIdgelDomeBox());// reward item 1
		        writeQ(buf, idgelDomePlayerReward.getIdgelDomeBoxCount());// reward item 1 count
		        writeD(buf, 0);// reward item 2
		        writeQ(buf, 0);// reward item 2 count
		        writeD(buf, 0);// bonus reward item 1
		        writeD(buf, 0);// bonus reward item 1 count
		        writeD(buf, 0);// bonus reward item 2
		        writeD(buf, 0);// bonus reward item 2 count
		        writeD(buf, 0);// additional reward
		        writeD(buf, 0);// additional reward count
		        writeC(buf, 1);
				break;
			case 6:
				writeD(buf, 100);
				IdgelDomePlayerReward[] idgelDomeElyos = idgelDomeReward.getPlayersByTeam(EventTeam.GREEN);
				for (int i = 0; i < idgelDomeElyos.length; i++) {
					IdgelDomePlayerReward reward = idgelDomeElyos[i];
					if (reward != null) {
						writeD(buf, 15); 
						writeD(buf, reward.getRemaningTime()); // bufftime
						writeD(buf, reward.getOwner());
					}
					else {
						writeD(buf, 0);
						writeD(buf, 0);
						writeD(buf, 0);
					}
				}
				IdgelDomePlayerReward[] idgelDomeAsmodians = idgelDomeReward.getPlayersByTeam(EventTeam.BLUE);
				for (int i = 0; i < idgelDomeAsmodians.length; i++) {
					IdgelDomePlayerReward reward = idgelDomeAsmodians[i];
					if (reward != null) {
						writeD(buf, 15);
						writeD(buf, reward.getRemaningTime()); // bufftime
						writeD(buf, reward.getOwner());
					}
					else {
						writeD(buf, 0);
						writeD(buf, 0);
						writeD(buf, 0);
					}
				}
				// elyos reward
				writeC(buf, 0);
				writeD(buf, 0);
				writeD(buf, 0);
				writeD(buf, 0); // asmodians 0
				writeD(buf, instanceScoreType.isReinforsing() ? 1 : 0xFFFF);// 1 | 65535 - 0xFFFF | 0
				// asmodians reward
				writeC(buf, 0);
				writeD(buf, 0);
				writeD(buf, 0);
				writeD(buf, 1); // elyos
				writeD(buf, instanceScoreType.isReinforsing() ? 1 : 0xFFFF); // 1 | 65535 - 0xFFFF | 0
				break;
			case 7: 
		        domeTable(buf, Race.ELYOS);
		        domeTable(buf, Race.ASMODIANS);
		        break;
			case 8: 
				writeD(buf, this.object);
		        break;
			case 10:
				writeC(buf, 0);
				writeD(buf, 0);
				writeD(buf, idgelDomeReward.getPointsByTeam(object == 0 ? EventTeam.BLUE : EventTeam.GREEN).intValue());
				writeD(buf, object); // elyos 0 asmodians 1
				writeD(buf, 0);
				break;
			case 11:
				writeC(buf, 0);
				writeD(buf, 0);
				writeD(buf, idgelDomeReward.getPointsByTeam(object == 0 ? EventTeam.BLUE : EventTeam.GREEN).intValue());
				writeD(buf, object); // elyos 0 asmodians 1
				writeD(buf, 0);
				break;
		}
	}
	
	private void domeTable(ByteBuffer buf, Race paramRace) {
		int i = 0;
	    Iterator<Player> localIterator = this.players.iterator();
	    IdgelDomePlayerReward idgelDomePlayerReward = null;
	    while (localIterator.hasNext()) {
	    	Player p = localIterator.next();
	    	if (paramRace.equals(p.getRace())) {
	    		idgelDomePlayerReward = idgelDomeReward.getPlayerReward(p.getObjectId());
	    		writeD(buf, p.getObjectId());
		        writeC(buf, p.getPlayerClass().getClassId());
		        writeC(buf, p.getAbyssRank().getRank().getId());
		        writeC(buf, 0);
		        writeH(buf, 0);
		        writeD(buf, idgelDomePlayerReward.getPvPKills());
		        writeD(buf, idgelDomePlayerReward.getPoints());
		        writeS(buf, p.getName(), 52);
		        i++;
	    	}
	    }
	    if (i < 12) {
	        writeB(buf, new byte[69 * (12 - i)]);
	    }
	    writeB(buf, new byte[897]);
	}
}
