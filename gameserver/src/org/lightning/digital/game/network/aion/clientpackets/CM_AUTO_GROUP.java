/**
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation, either version 3 of the License, or (at your option) any
 * later version.
 *
 * aion-unique is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.model.autogroup.EntryRequestType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.instance.periodic.PeriodicInstanceManager;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Shepper, Guapo, nrg
 */
public class CM_AUTO_GROUP extends AionClientPacket {

	private int instanceMaskId;
	private byte windowId;
	private byte entryRequestId;

	public CM_AUTO_GROUP(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		instanceMaskId = readD();
		windowId = (byte) readC();
		entryRequestId = (byte) readC();
	}

	@Override
	protected void runImpl() {
		Player player = getConnection().getActivePlayer();
		if (!AutoGroupConfig.AUTO_GROUP_ENABLE) {
			PacketSendUtility.sendMessage(player, "Auto Group is disabled");
			return;
		}
		
		if(instanceMaskId >= 21 && instanceMaskId <= 38) { //arenas
			switch (windowId) {
				case 100:
					EntryRequestType ert = EntryRequestType.getTypeById(entryRequestId);
					if (ert == null) {
						return;
					}
					AutoGroupService.getInstance().startLooking(player, instanceMaskId, ert);
					break;
				case 101:
					AutoGroupService.getInstance().unregisterLooking(player, instanceMaskId);
					break;
				case 102:
					AutoGroupService.getInstance().pressEnter(player, instanceMaskId);
					break;
				case 103:
					AutoGroupService.getInstance().cancelEnter(player, instanceMaskId);
					break;
				case 104:
					PeriodicInstanceManager.getInstance().handleRequest(player, (byte) instanceMaskId);
					break;
				case 105:
					// DredgionRegService.getInstance().failedEnterDredgion(player);
					break;
			}
		}
		else { //battlegrounds
			switch (windowId) {
				case 100:
					BgService.getInstance().registerPlayer(player);
					break;
				case 101:
					BgService.getInstance().cancelRegister(player);
					break;
				case 102:
					AutoGroupService.getInstance().pressEnter(player, instanceMaskId);
					break;
				case 103:
					AutoGroupService.getInstance().cancelEnter(player, instanceMaskId);
					break;
				case 104:
					BgService.getInstance().openRegWindow( player);	
					//DredgionService2.getInstance().showWindow(player, instanceMaskId);
					break;
				case 105:
					// DredgionRegService.getInstance().failedEnterDredgion(player);
					break;
			}
		}
	}

}