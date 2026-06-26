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
package org.lightning.digital.game.handlers.events.mixFight;

import java.util.HashMap;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.ResPlayerPositionService;
import org.lightning.digital.game.engines.events.services.TeamKillerSerisService;
import org.lightning.digital.game.handlers.events.CustomEventInfoService;
import org.lightning.digital.game.handlers.events.MixFightBaseEventHandler;
import org.lightning.digital.game.handlers.events.PeriodicRewardEndEventService;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Interlude
 */
@EventID(5300)
public class MixFight2EventHandler_5300 extends MixFightBaseEventHandler {

	public void onEventCreate(WorldMapInstance inst) {
		      super.onEventCreate(inst);
		      super.openAllDoors();
		      super.setRatingPoints(new PlayerEventRatingService(RatingType.PLAYER_CLASS, EventRatingType.GROUP, this.instance));
		      this.eventInfoService = new CustomEventInfoService(this.instance, this.eventTemplate);
		      this.instanceGroups = new HashMap<Integer, PlayerGroup>();
		      this.resPositionService = new ResPlayerPositionService(this.instance, this.eventTemplate);
		      this.rewardEndEventService = new PeriodicRewardEndEventService(this.instance, this.eventTemplate, this, "MIX_NIGHT", 5);
		      this.teamKillersSeries = new TeamKillerSerisService(this.instance);
		   }	

	   public String getLegionName(Player player) {
		      return "\ue06e MIX-NIGHT \ue06e";
		   }
	
}
