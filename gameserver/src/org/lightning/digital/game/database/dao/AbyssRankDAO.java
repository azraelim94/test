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
package org.lightning.digital.game.database.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.model.AGPoint;
import org.lightning.digital.game.model.AbyssRankingResult;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.AbyssRank;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

import com.aionemu.commons.database.DAO;

/**
 * @author ATracer
 */
public abstract class AbyssRankDAO implements DAO {

    @Override
    public final String getClassName() {
        return AbyssRankDAO.class.getName();
    }

    public abstract void loadAbyssRank(Player player);
    
    public abstract AbyssRank loadAbyssRank(int playerId);
    
    public abstract boolean storeAbyssRank(Player player);
    
    public abstract ArrayList<AbyssRankingResult> getAbyssRankingPlayers(Race race, int gp, int days);
    
    public abstract ArrayList<AbyssRankingResult> getAbyssRankingLegions(Race race);
    
    public abstract void loadPlayersGp(Race race, int gp, int offlineDays, Map<Integer, AGPoint> map);
    
    public abstract void loadPlayersAp(Race race, int ap, int offlineDays, Map<Integer, AGPoint> map);
    
    public abstract void updateAbyssRank(int playerId, AbyssRankEnum newRank);
    
    public abstract void updateRankList(int offlineDays);
    
    public abstract List<Integer> loadWeeklyRewardPlayers(int rank);
    
    public abstract void updateGp(int playerId, AbyssRank rank);
}
