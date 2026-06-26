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
package org.lightning.digital.game.engines.events.restrictions;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.engines.events.models.EventType;
import org.lightning.digital.game.engines.events.restrictions.handler.DefaultRestrictionEvent;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author WeRn
 *
 */
public class RestrictionEventManager {

	private Map<EventType, AbstractRestrictionEvent> restrictions = new HashMap<>();

	public RestrictionEventManager() {
		LoggerManager.info("[RestrictionEventManager]: Load manager.", LoggerType.CONSOLE);
		this.restrictions.put(EventType.NONE, new DefaultRestrictionEvent());
	}
	
	private AbstractRestrictionEvent getRestrictionType(Player player) {
		AbstractRestrictionEvent restriction = restrictions.get(EventType.NONE);
		restriction.setEventTemplate(player.getPosition().getWorldMapInstance().getEventHandler().getEventTemplate());
		return restriction;
	}
	
	private boolean getUseRestricted(Player player) {
		WorldMapInstance wmi = player.getPosition().getWorldMapInstance();
		if (wmi.getInstanceType() == InstanceType.NORMAL)
			return false;
		if (wmi.getEventHandler() == null)
			return false;
		if (wmi.getInstanceHandler() != null)
			return false;
		if (!player.getEventSettings().isInEventLocation())
			return false;
		return true;
	}
	
	public boolean isRestricted(Player player, EventRestrictionType ert) {
		if (!getUseRestricted(player))
			return false;
		if (getRestrictionType(player).getEventTemplate() == null)
			return false;
			
		switch(ert) {
			case PUBLIC_CHAT:
				return !getRestrictionType(player).canPublicChat(player);
			case PRIVATE_CHAT:
				return !getRestrictionType(player).canPrivateChat(player);
			case GROUP_CHAT:
				return !getRestrictionType(player).canGroupChat(player);
			case LEGION_CHAT:
				return !getRestrictionType(player).canLegionChat(player);
			case WINDSTREAM:
				return !getRestrictionType(player).canUseWindstream(player);
			case SHOW_BRAND:
				return !getRestrictionType(player).canShowBrand(player);
			case LEAVE_GROUP:
				return !getRestrictionType(player).canLeaveGroup(player);
			case LEAVE_ALLIANCE:
				return !getRestrictionType(player).canLeaveAlliance(player);
			case LEAVE_LEAGUE:
				return !getRestrictionType(player).canLeaveLeague(player);
			case FLY:
				return !getRestrictionType(player).canFly(player);
			case RIDE:
				return !getRestrictionType(player).canRide(player);
			case GLIDE:
				return !getRestrictionType(player).canGlide(player); //
			case PRIVATE_STORE:
				return !getRestrictionType(player).canPrivateStore(player); //
			case TRADE:
				return !getRestrictionType(player).canTrade(player); //
			case GOODSTONE:
				return !getRestrictionType(player).canGodstones(player); //TODO
			default:
				return false;
		}
	}
	
	public boolean isRestricted(Player inviter, Player invited, EventRestrictionType ert) {
		if (!getUseRestricted(invited))
			return false;
			
		switch(ert) {
			case INVITE_GROUP:
				return !getRestrictionType(invited).canInviteGroup(inviter, invited);
			case INVITE_ALLIANCE:
				return !getRestrictionType(invited).canInviteAlliance(inviter, invited);
			case INVITE_LEAGUE:
				return !getRestrictionType(invited).canInviteLeague(inviter, invited);
			
			default:
				return false;
		}
	}
	
    public static RestrictionEventManager getInstance() {
        return SingletonHolder.instance;
    }
    
    private static final class SingletonHolder {
        protected static final RestrictionEventManager instance = new RestrictionEventManager();
    }
}
