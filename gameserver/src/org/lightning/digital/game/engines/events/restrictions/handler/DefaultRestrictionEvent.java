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
package org.lightning.digital.game.engines.events.restrictions.handler;

import org.lightning.digital.game.engines.events.restrictions.AbstractRestrictionEvent;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class DefaultRestrictionEvent extends AbstractRestrictionEvent {

	@Override
	public boolean canPublicChat(Player player) {
		if (getEventTemplate().getRestrictions().isCancelPublicChat()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canPrivateChat(Player player) {
		if (getEventTemplate().getRestrictions().isCancelPrivateChat()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canGroupChat(Player player) {
		if (getEventTemplate().getRestrictions().isCancelGroupChat()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canLegionChat(Player player) {
		if (getEventTemplate().getRestrictions().isCancelLegionChat()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canUseWindstream(Player player) {
		if (getEventTemplate().getRestrictions().isCancelWindstream()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canShowBrand(Player player) {
		if (getEventTemplate().getRestrictions().isCancelShowBrand()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canLeaveGroup(Player player) {
		if (getEventTemplate().getRestrictions().isCancelLeaveGroup()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canLeaveAlliance(Player player) {
		if (getEventTemplate().getRestrictions().isCancelLeaveAlliance()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canLeaveLeague(Player player) {
		if (getEventTemplate().getRestrictions().isCancelLeaveLeague()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canFly(Player player) {
		if (getEventTemplate().getRestrictions().isCancelFly()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canInviteGroup(Player inviter, Player invited) {
		if (getEventTemplate().getRestrictions().isCancelInviteGroup()) {
			PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_PARTY_HE_REJECT_INVITATION(invited.getName()));
			return false;
		}
		return true;
	}

	@Override
	public boolean canInviteAlliance(Player inviter, Player invited) {
		if (getEventTemplate().getRestrictions().isCancelInviteAlliance()) {
			PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_PARTY_ALLIANCE_HE_REJECT_INVITATION(invited.getName()));
			return false;
		}
		return true;
	}

	@Override
	public boolean canInviteLeague(Player inviter, Player invited) {
		if (getEventTemplate().getRestrictions().isCancelInviteLeague()) {
			PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_PARTY_ALLIANCE_HE_REJECT_INVITATION(invited.getName()));
			return false;
		}
		return true;
	}
	
	@Override
	public boolean canRide(Player player) {
		if (getEventTemplate().getRestrictions().isCancelRide()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401099));
			return false;
		}
		return true;
	}

	@Override
	public boolean canGlide(Player player) {
		if (getEventTemplate().getRestrictions().isCancelGlide()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canPrivateStore(Player player) {
		if (getEventTemplate().getRestrictions().isCancelPrivateStore()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canTrade(Player player) {
		if (getEventTemplate().getRestrictions().isCancelTrade()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}

	@Override
	public boolean canGodstones(Player player) {
		if (getEventTemplate().getRestrictions().isCancelGoodstones()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Запрещено.");
			return false;
		}
		return true;
	}
}
