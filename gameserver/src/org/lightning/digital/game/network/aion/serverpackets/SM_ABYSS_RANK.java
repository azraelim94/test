/*
 * This file is part of aion-unique <www.aion-unique.org>.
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
package org.lightning.digital.game.network.aion.serverpackets;


import org.lightning.digital.game.model.gameobjects.player.AbyssRank;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author WeRn
 */
public class SM_ABYSS_RANK extends AionServerPacket {

	private AbyssRank rank;
	private int currentRankId;

	public SM_ABYSS_RANK(AbyssRank rank) {
		this.rank = rank;
		this.currentRankId = rank.getRank().getId();
	}

	@Override
	protected void writeImpl(AionConnection con) {
    	writeQ(this.rank.getAp());
        writeD(this.rank.getGp());     
        writeD(this.currentRankId);
        writeD(this.rank.getTopRanking());       
        writeD(100);       
        writeD(this.rank.getAllKill());
        writeD(this.rank.getMaxRank());        
        writeD(this.rank.getDailyKill());
        writeQ(this.rank.getDailyAP());
        writeD(this.rank.getDailyGP());        
        writeD(this.rank.getWeeklyKill());
        writeQ(this.rank.getWeeklyAP());
        writeD(this.rank.getWeeklyGP());      
        writeD(this.rank.getLastKill());
        writeQ(this.rank.getLastAP());
        writeD(this.rank.getLastGP());

		writeC(0x00); // unk
	}
}
