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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team.legion.LegionMemberEx;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.utils.ChatUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;

import com.google.common.base.Predicate;

/**
 * @author WeRn
 *
 */
@AdminCommandName("playerinfo")
public class PlayerInfoAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			PacketSendUtility.sendMessage(player, "syntax //playerinfo <playername> <loc | item | group | skill | legion | ap | chars | knownlist[info|add|remove] | visual[see|notsee]> ");
			return;
		}

		Player target = World.getInstance().findPlayer(Util.convertName(params[0]));

		if (target == null) {
			PacketSendUtility.sendMessage(player, "Selected player is not online!");
			return;
		}

		PacketSendUtility.sendMessage(
				player,
				"\n[Info about " + target.getName() + "]\n-common: lv" + target.getLevel() + "("
				+ target.getCommonData().getExpShown() + " xp), " + target.getRace() + ", "
				+ target.getPlayerClass() + "\n-ip: " + target.getClientConnection().getIP() + "\n" + "-account name: "
				+ target.getClientConnection().getAccount().getName() + "\n");

		if (params.length < 2)
			return;

		if (params[1].equals("item")) {
			StringBuilder strbld = new StringBuilder("-items in inventory:\n");

			List<Item> items = target.getInventory().getItemsWithKinah();
			Iterator<Item> it = items.iterator();

			if (items.isEmpty())
				strbld.append("none\n");
			else
				while (it.hasNext()) {

					Item act = it.next();
					strbld.append("    " + act.getItemCount() + "(s) of " + ChatUtil.item(act.getItemTemplate().getTemplateId())
							+ "\n");
				}
			items.clear();
			items = target.getEquipment().getEquippedItems();
			it = items.iterator();
			strbld.append("-equipped items:\n");
			if (items.isEmpty())
				strbld.append("none\n");
			else
				while (it.hasNext()) {
					Item act = it.next();
					strbld.append("    " + act.getItemCount() + "(s) of " + ChatUtil.item(act.getItemTemplate().getTemplateId())
							+ "\n");
				}

			//items.clear();
			items = target.getWarehouse().getItemsWithKinah();
			it = items.iterator();
			strbld.append("-items in warehouse:\n");
			if (items.isEmpty())
				strbld.append("none\n");
			else
				while (it.hasNext()) {
					Item act = it.next();
					strbld.append("    " + act.getItemCount() + "(s) of " + "[item:" + act.getItemTemplate().getTemplateId()
							+ "]" + "\n");
				}
			showAllLines(player, strbld.toString());
		}
		else if (params[1].equals("group")) {
			final StringBuilder strbld = new StringBuilder("-group info:\n  Leader: ");

			PlayerGroup group = target.getPlayerGroup2();
			if (group == null)
				PacketSendUtility.sendMessage(player, "-group info: no group");
			else {
				strbld.append(group.getLeader().getName() + "\n  Members:\n");
				group.applyOnMembers(new Predicate<Player>() {

					@Override
					public boolean apply(Player player) {
						strbld.append("    " + player.getName() + "\n");
						return true;
					}

				});
				PacketSendUtility.sendMessage(player, strbld.toString());
			}

		}
		else if (params[1].equals("skill")) {
			StringBuilder strbld = new StringBuilder("-list of skills:\n");

			PlayerSkillEntry sle[] = target.getSkillList().getAllSkills();

			for (int i = 0; i < sle.length; i++)
				strbld.append("    level " + sle[i].getSkillLevel() + " of " + sle[i].getSkillName() + "\n");
			showAllLines(player, strbld.toString());
		}
		else if (params[1].equals("loc")) {
			String chatLink = ChatUtil.position(target.getName(), target.getPosition());
			PacketSendUtility.sendMessage(
					player,
					"- " + chatLink + "'s location:\n  mapid: " + target.getWorldId() + "\n  X: " + target.getX() + " Y: "
					+ target.getY() + "Z: " + target.getZ() + "heading: " + target.getHeading());
		}
		else if (params[1].equals("legion")) {
			StringBuilder strbld = new StringBuilder();

			Legion legion = target.getLegion();
			if (legion == null)
				PacketSendUtility.sendMessage(player, "-legion info: no legion");
			else {
				ArrayList<LegionMemberEx> legionmemblist = LegionService.getInstance().loadLegionMemberExList(legion, null);
				Iterator<LegionMemberEx> it = legionmemblist.iterator();

				strbld.append("-legion info:\n  name: " + legion.getLegionName() + ", level: " + legion.getLegionLevel()
						+ "\n  members(online):\n");
				while (it.hasNext()) {
					LegionMemberEx act = it.next();
					strbld.append("    " + act.getName() + "(" + ((act.isOnline() == true) ? "online" : "offline") + ")"
							+ act.getRank().toString() + "\n");
				}
			}
			showAllLines(player, strbld.toString());
		}
		else if (params[1].equals("ap")) {
			PacketSendUtility.sendMessage(player, "AP info about " + target.getName());
			PacketSendUtility.sendMessage(player, "Total AP = " + target.getAbyssRank().getAp());
			PacketSendUtility.sendMessage(player, "Total Kills = " + target.getAbyssRank().getAllKill());
			PacketSendUtility.sendMessage(player, "Today Kills = " + target.getAbyssRank().getDailyKill());
			PacketSendUtility.sendMessage(player, "Today AP = " + target.getAbyssRank().getDailyAP());
		}
		else if (params[1].equals("chars")) {
			PacketSendUtility.sendMessage(player, "Others characters of " + target.getName() + " (" + target.getClientConnection().getAccount().size() + ") :");

			Iterator<PlayerAccountData> data = target.getClientConnection().getAccount().iterator();
			while (data.hasNext()) {
				PlayerAccountData d = data.next();
				if (d != null && d.getPlayerCommonData() != null) {
					PacketSendUtility.sendMessage(player, d.getPlayerCommonData().getName());
				}
			}
		}
		else if (params[1].equals("knownlist")) {
			if (params[2].equals("info")) {
				PacketSendUtility.sendMessage(player, "KnownList of " + target.getName());

				for (VisibleObject obj : target.getKnownList().getKnownObjects().values())
					PacketSendUtility.sendMessage(player, obj.getName() + " objectId:" + obj.getObjectId());
			}
			else if (params[2].equals("add")) {
				int objId = Integer.parseInt(params[3]);
				VisibleObject obj = World.getInstance().findVisibleObject(objId);
				if (obj != null && !target.getKnownList().getKnownObjects().containsKey(objId))
					target.getKnownList().getKnownObjects().put(objId, obj);
			}
			else if (params[2].equals("remove")) {
				int objId = Integer.parseInt(params[3]);
				VisibleObject obj = World.getInstance().findVisibleObject(objId);
				if (obj != null && target.getKnownList().getKnownObjects().containsKey(objId))
					target.getKnownList().getKnownObjects().remove(objId);
			}
		}
		else if (params[1].equals("visual")) {
			if (params[2].equals("info")) {
				PacketSendUtility.sendMessage(player, "VisualList of " + target.getName());

				for (VisibleObject obj : target.getKnownList().getVisibleObjects().values())
					PacketSendUtility.sendMessage(player, obj.getName() + " objectId:" + obj.getObjectId());
			}
			else if (params[2].equals("see")) {
				int objId = Integer.parseInt(params[3]);
				Player p = World.getInstance().findPlayer(objId);
				target.getController().see(p);
			}
			else if (params[2].equals("notsee")) {
				int objId = Integer.parseInt(params[3]);
				Player p = World.getInstance().findPlayer(objId);
				target.getController().notSee(p, DeleteType.IN_RANGE);
			}
		}
		else {
			PacketSendUtility.sendMessage(player, "bad switch!");
			PacketSendUtility.sendMessage(player, "syntax //playerinfo <playername> <loc | item | group | skill | legion | ap | chars | knownlist[info|add|remove] | visual[see|notsee]> ");
		}
	}

	private void showAllLines(Player admin, String str) {
		int index = 0;
		String[] strarray = str.split("\n");

		while (index < strarray.length - 20) {
			StringBuilder strbld = new StringBuilder();
			for (int i = 0; i < 20; i++, index++) {
				strbld.append(strarray[index]);
				if (i < 20 - 1)
					strbld.append("\n");
			}
			PacketSendUtility.sendMessage(admin, strbld.toString());
		}
		int odd = strarray.length - index;
		StringBuilder strbld = new StringBuilder();
		for (int i = 0; i < odd; i++, index++)
			strbld.append(strarray[index] + "\n");
		PacketSendUtility.sendMessage(admin, strbld.toString());
	}

}
