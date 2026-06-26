/*
 * This file is part of aion-lightning <aion-lightning.com>.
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
package org.lightning.digital.game.engines.events.templates;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "restrictions")
public class Restrictions {

	@XmlAttribute(name = "public_chat")
	private boolean cancelPublicChat;
	
	@XmlAttribute(name = "private_chat")
	private boolean cancelPrivateChat;

	@XmlAttribute(name = "group_chat")
	private boolean cancelGroupChat;
	
	@XmlAttribute(name = "legion_chat")
	private boolean cancelLegionChat;
	
	@XmlAttribute(name = "windstream")
	private boolean cancelWindstream;
	
	@XmlAttribute(name = "show_brand")
	private boolean cancelShowBrand;
	
	@XmlAttribute(name = "leave_group")
	private boolean cancelLeaveGroup;
	
	@XmlAttribute(name = "leave_alliance")
	private boolean cancelLeaveAlliance;
	
	@XmlAttribute(name = "leave_league")
	private boolean cancelLeaveLeague;
	
	@XmlAttribute(name = "invite_group")
	private boolean cancelInviteGroup;
	
	@XmlAttribute(name = "invite_alliance")
	private boolean cancelInviteAlliance;
	
	@XmlAttribute(name = "invite_league")
	private boolean cancelInviteLeague;
	
	@XmlAttribute(name = "fly")
	private boolean cancelFly;
	
	@XmlAttribute(name = "ride")
	private boolean cancelRide;
	
	@XmlAttribute(name = "glide")
	private boolean cancelGlide;
	
	@XmlAttribute(name = "private_store")
	private boolean cancelPrivateStore;
	
	@XmlAttribute(name = "trade")
	private boolean cancelTrade;
	
	@XmlAttribute(name = "goodstones")
	private boolean cancelGoodstones;

	public boolean isCancelPublicChat() {
		return cancelPublicChat;
	}

	public boolean isCancelPrivateChat() {
		return cancelPrivateChat;
	}

	public boolean isCancelGroupChat() {
		return cancelGroupChat;
	}
	
	public boolean isCancelLegionChat() {
		return cancelLegionChat;
	}
	
	public boolean isCancelWindstream() {
		return cancelWindstream;
	}

	public boolean isCancelShowBrand() {
		return cancelShowBrand;
	}

	public boolean isCancelLeaveGroup() {
		return cancelLeaveGroup;
	}

	public boolean isCancelLeaveAlliance() {
		return cancelLeaveAlliance;
	}

	public boolean isCancelLeaveLeague() {
		return cancelLeaveLeague;
	}

	public boolean isCancelInviteGroup() {
		return cancelInviteGroup;
	}

	public boolean isCancelInviteAlliance() {
		return cancelInviteAlliance;
	}
	
	public boolean isCancelInviteLeague() {
		return cancelInviteLeague;
	}

	public boolean isCancelFly() {
		return cancelFly;
	}

	public boolean isCancelGlide() {
		return cancelGlide;
	}

	public boolean isCancelPrivateStore() {
		return cancelPrivateStore;
	}
	
	public boolean isCancelTrade() {
		return cancelTrade;
	}

	public boolean isCancelGoodstones() {
		return cancelGoodstones;
	}

	public boolean isCancelRide() {
		return cancelRide;
	}
}
