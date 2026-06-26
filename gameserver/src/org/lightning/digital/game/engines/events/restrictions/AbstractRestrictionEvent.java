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

import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public abstract class AbstractRestrictionEvent {
	
	private CustomEvent eventTemplate;
	
	public void setEventTemplate(CustomEvent eventTemplate) {
		this.eventTemplate = eventTemplate;
	}
	
	public CustomEvent getEventTemplate() {
		return eventTemplate;
	}
//	
//	boolean canUseSkill(Player player, Skill skill);
//	
//	boolean canUseItem(Player player, Item item);
//	
	public abstract boolean canPublicChat(Player player);
	
	public abstract boolean canPrivateChat(Player player);
	
	public abstract boolean canGroupChat(Player player);
	
	public abstract boolean canLegionChat(Player player);
	
//	boolean canStartUseItem(Player player, Npc npc);
	
	public abstract boolean canUseWindstream(Player player);
	
//	boolean canSummonAttack(Player player, Summon summon);
//	
//	boolean canSummonCastspell(Player player, Summon summon);
//	
//	boolean canSummonCommand(Player player, Summon summon);

	public abstract boolean canShowBrand(Player player);
	
//	boolean canActionItems(Player player, Item item, int eventId);
	
	public abstract boolean canLeaveGroup(Player player);
	
	public abstract boolean canLeaveAlliance(Player player);
	
	public abstract boolean canLeaveLeague(Player player);
	
	public abstract boolean canFly(Player player);
	
	public abstract boolean canInviteGroup(Player inviter, Player invited);
	
	public abstract boolean canInviteAlliance(Player inviter, Player invited);
	
	public abstract boolean canInviteLeague(Player inviter, Player invited);
	
//	boolean canOpenDoor(Player player, StaticDoor door);
	
	public abstract boolean canRide(Player player);
	
	public abstract boolean canGlide(Player player);
	
	public abstract boolean canPrivateStore(Player player);
	
	public abstract boolean canTrade(Player player);
	
//	boolean canChangeEquip(Player player);
	
	public abstract boolean canGodstones(Player player);
}
