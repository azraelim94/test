/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.lightning.digital.game.model.gameobjects.player;

import org.lightning.digital.game.engines.world.WorldService;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.services.WorldActionService;

/**
 * @author WeRn
 */
public enum RewardType {
	AP_PLAYER {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.AP_BOOST, 100).getCurrent() / 100f;
			WorldActionService.getInstance().onAddAp(player, (int) reward);
			WorldService.onAddAp(player, (int) reward);
			return (long) (reward * player.getRates().getApPlayerGainRate() * statRate);
		}
	},
	AP_NPC {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.AP_BOOST, 100).getCurrent() / 100f;
			return (long) (reward * player.getRates().getApNpcRate() * statRate);
		}
	},
	GP_NPC {
		@Override
		public long calcReward(Player player, long reward) {
			return (long) (reward * player.getRates().getGpNpcRate());
		}
	},
	HUNTING {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.BOOST_HUNTING_XP_RATE, 100).getCurrent() / 100f;
			float legionOnlineBonus = 1f;
			if(player.isLegionMember() && player.getLegion().hasBonus()) {
				legionOnlineBonus = 1.1f;
			}
			return (long) (reward * player.getRates().getXpRate() * statRate * legionOnlineBonus);
		}
	},
	GROUP_HUNTING {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.BOOST_GROUP_HUNTING_XP_RATE, 100).getCurrent() / 100f;
			float legionOnlineBonus = 1f;
			if(player.isLegionMember() && player.getLegion().hasBonus()) {
				legionOnlineBonus = 1.1f;
			}
			return (long) (reward * player.getRates().getGroupXpRate() * statRate * legionOnlineBonus);
		}
	},
	PVP_KILL {

		@Override
		public long calcReward(Player player, long reward) {
			return (reward);
		}
	},
	QUEST {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.BOOST_QUEST_XP_RATE, 100).getCurrent() / 100f;
			return (long) (reward * player.getRates().getQuestXpRate() * statRate);
		}
	},
	CRAFTING {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.BOOST_CRAFTING_XP_RATE, 100).getCurrent() / 100f;
			float legionOnlineBonus = 1f;
			if(player.isLegionMember() && player.getLegion().hasBonus()) {
				legionOnlineBonus = 1.1f;
			}
			return (long) (reward * player.getRates().getCraftingXPRate() * statRate * legionOnlineBonus);
		}
	},
	GATHERING {

		@Override
		public long calcReward(Player player, long reward) {
			float statRate = player.getGameStats().getStat(StatEnum.BOOST_GATHERING_XP_RATE, 100).getCurrent() / 100f;
			float legionOnlineBonus = 1f;
			if(player.isLegionMember() && player.getLegion().hasBonus()) {
				legionOnlineBonus = 1.1f;
			}
			return (long) (reward * player.getRates().getGatheringXPRate() * statRate * legionOnlineBonus);
		}
	};

	public abstract long calcReward(Player player, long reward);
}
