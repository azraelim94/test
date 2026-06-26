/**
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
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
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;


import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.RegistrationProperties;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.custom.bg.BgWindow;

/**
 * @author SheppeR, Guapo, nrg
 */
public class SM_AUTO_GROUP extends AionServerPacket {
	private int windowId;
	private int instanceMaskId;
	private int mapId;
	private int messageId;
	private int titleId;
	private int waitTime;
	private boolean close;
	String name = StringUtils.EMPTY;
	
	public SM_AUTO_GROUP(AutoGroupType agt, int windowId) {
		this.windowId = windowId;
		this.instanceMaskId = agt.getInstanceMaskId();
		this.mapId = agt.getInstanceMapId();
		this.messageId = agt.getNameId();
		this.titleId = agt.getTittleId();
		this.waitTime = 0;
		this.close = false;
	}

	public SM_AUTO_GROUP(AutoGroupType agt, int windowId, boolean close) {
		this(agt, windowId);
		this.close = close;
	}

	public SM_AUTO_GROUP(AutoGroupType agt, int windowId, int waitTime, String name) {
		this(agt, windowId);
		this.waitTime = waitTime;
		this.name = name;
	}
	
	public SM_AUTO_GROUP(CustomEvent event, int windowId) {
		this.windowId = windowId;
		RegistrationProperties reg = event.getRegProperties();
		int divider = reg.getTeamsRequired() > 0 ? reg.getTeamsRequired() : reg.getPlayersRequired();
		int playersPerTeam = reg.getPlayersRequired() / divider;
		if(playersPerTeam > 1) {	//group or alliance
			this.instanceMaskId = 1;
			this.mapId = 300110000;
		}
		else {	//solo
			if(windowId == BgWindow.ENTRY_ICON.getId()) {
				this.instanceMaskId = 1;
				this.mapId = 300110000;
			}
			else {
				this.instanceMaskId = 100;
				this.mapId = 300110000;
			}
		}
		this.messageId = 404669;
		this.titleId = 404669;
		this.waitTime = 0;
		this.close = false;
	}

	public SM_AUTO_GROUP(CustomEvent event, int windowId, boolean close) {
		this(event, windowId);
		this.close = close;
	}

	public SM_AUTO_GROUP(CustomEvent event, int windowId, int waitTime, String name) {
		this(event, windowId);
		this.waitTime = waitTime;
		this.name = name;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(this.instanceMaskId);
		writeC(this.windowId);
		writeD(this.mapId);
		switch (this.windowId) {
			case 0: // request entry
				writeD(this.messageId);
				writeD(this.titleId);
				writeD(0);
				break;
			case 1: // waiting window
				writeD(0);
				writeD(0);
				writeD(this.waitTime); //entry type
				break;
			case 2: // cancel looking
				writeD(0);
				writeD(0);
				writeD(0);
				break;
			case 3: // pass window
				writeD(0);
				writeD(0);
				writeD(this.waitTime);
				break;
			case 4: // enter window
				writeD(0);
				writeD(0);
				writeD(0);
				break;
			case 5: // after you click enter
				writeD(0);
				writeD(0);
				writeD(0);
				break;
			case 6: // entry icon
				writeD(this.messageId);
				writeD(this.titleId);
				writeD(this.close ? 0 : 1);
				break;
			case 7: // failed window
				writeD(this.messageId);
				writeD(this.titleId);
				writeD(0);
				break;
			case 8: // on login
				writeD(0);
				writeD(0);
				writeD(this.waitTime);
				break;
		}
		writeC(0);
		writeS(this.name);
	}
}
