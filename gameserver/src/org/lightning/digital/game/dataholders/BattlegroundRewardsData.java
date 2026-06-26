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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.engines.events.templates.battlegroundRewards.BattlegroundRewards;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "battleground_rewards")
public class BattlegroundRewardsData {
	
	@XmlElement(name ="battleground_reward")
	private List<BattlegroundRewards> battlegroundReward;
	
	private Map<Integer, BattlegroundRewards> rewardsByRewardId = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(battlegroundReward == null)
			battlegroundReward = new ArrayList<BattlegroundRewards>();
		for(BattlegroundRewards lr : battlegroundReward) {
			if (lr.isEnabled())
				if (rewardsByRewardId.containsKey(lr.getRewardId())) {
					throw new GameServerError("An message with this rewardId: " + lr.getRewardId() + " already exists in the list. The message cannot be repeated.");
				}
			rewardsByRewardId.put(lr.getRewardId(), lr);
		}
		battlegroundReward.clear();
		battlegroundReward = null;
	}
	
	public Collection<BattlegroundRewards> getLocationRewards() {
		return rewardsByRewardId.values();
	}
	
	public BattlegroundRewards getBattlegroundReward(int id) {
		return rewardsByRewardId.get(id);
	}
	
	public int size() {
		return this.rewardsByRewardId.size();
	}
}
