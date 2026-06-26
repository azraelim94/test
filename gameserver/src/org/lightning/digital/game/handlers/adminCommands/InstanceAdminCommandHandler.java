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
package org.lightning.digital.game.handlers.adminCommands;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.instance.periodic.DredgionService2;
import org.lightning.digital.game.services.instance.periodic.EngulfedOphidianBridgeService;
import org.lightning.digital.game.services.instance.periodic.IronWallFrontService;
import org.lightning.digital.game.services.instance.periodic.KamarBattlefieldService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("instance")
public class InstanceAdminCommandHandler extends GeneralAdminCommandHandler {

	private static final String SYNTAX = "Syntax: //instance start (kamar|dredgion|ophidian_bridge|iron_wall_front)>"
			+ "//instance end (kamar|dredgion|ophidian_bridge|iron_wall_front)";
	
	@Override
	public void execute(Player player, String... params) {
		if(params == null || params.length == 0) {
			PacketSendUtility.sendMessage(player, SYNTAX);
			return;
		}
		String cmd = params[0];
		if(cmd.equalsIgnoreCase("start")) {
			if(params.length < 2) {
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}
			String instance = params[1];
			startInstance(player, instance);
		}
		else if(cmd.equalsIgnoreCase("end")) {
			if(params.length < 2) {
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}
			String instance = params[1];
			stopInstance(player, instance);
		}
	}
	
	private void startInstance(Player admin, String instanceName) {
		try {
			if(instanceName.equalsIgnoreCase("kamar")) {
				if(KamarBattlefieldService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" is already started, can't start twice.");
				}
				else {
					KamarBattlefieldService.getInstance().startRegistration();
					PacketSendUtility.sendMessage(admin, instanceName+" started successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("dredgion")) {
				if(DredgionService2.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" is already started, can't start twice.");
				}
				else {
					DredgionService2.getInstance().startRegistration();;
					PacketSendUtility.sendMessage(admin, instanceName+" started successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("ophidian_bridge")) {
				if(EngulfedOphidianBridgeService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" is already started, can't start twice.");
				}
				else {
					EngulfedOphidianBridgeService.getInstance().startRegistration();;
					PacketSendUtility.sendMessage(admin, instanceName+" started successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("iron_wall_front")) {
				if(IronWallFrontService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" is already started, can't start twice.");
				}
				else {
					IronWallFrontService.getInstance().startRegistration();
					PacketSendUtility.sendMessage(admin, instanceName+" started successfully.");
				}
			}
			else {
				PacketSendUtility.sendMessage(admin, instanceName+" - unknown instance name.");
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(admin, "Something went wrong, can't start requested instance. See \"error.log\" for more details");
		}
	}
	
	private void stopInstance(Player admin, String instanceName) {
		try {
			if(instanceName.equalsIgnoreCase("kamar")) {
				if(!KamarBattlefieldService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" isn't started, can't end.");
				}
				else {
					KamarBattlefieldService.getInstance().stopRegistration();
					PacketSendUtility.sendMessage(admin, instanceName+" stopped successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("dredgion")) {
				if(!DredgionService2.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" isn't started, can't end.");
				}
				else {
					DredgionService2.getInstance().stopRegistration();
					PacketSendUtility.sendMessage(admin, instanceName+" stopped successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("ophidian_bridge")) {
				if(!EngulfedOphidianBridgeService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" isn't started, can't end.");
				}
				else {
					EngulfedOphidianBridgeService.getInstance().stopRegistration();;
					PacketSendUtility.sendMessage(admin, instanceName+" stopped successfully.");
				}
			}
			else if(instanceName.equalsIgnoreCase("iron_wall_front")) {
				if(!IronWallFrontService.getInstance().isRegisterAvailable()) {
					PacketSendUtility.sendMessage(admin, instanceName+" isn't started, can't end.");
				}
				else {
					IronWallFrontService.getInstance().stopRegistration();
					PacketSendUtility.sendMessage(admin, instanceName+" stopped successfully.");
				}
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(admin, "Something went wrong, can't start requested instance. See \"error.log\" for more details");
		}
	}

}
