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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("useskill")
public class UseSkillAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private final String SYNTAX = "Syntax: //skill <skillId> <skillLevel> [true|false|target] <duration>";

	@Override
	public void execute(Player player, String... params) {
		if (params.length > 4 || params.length <= 0) {
			onFail(player, null);
			return;
		}
		
		if (params[0].equalsIgnoreCase("help")) {
			PacketSendUtility.sendMessage(player, SYNTAX + " \n" +
				"TARGET - targetted creature will use skill on its target.\n" +
				"TRUE - effect of skill is applied without any checks.\n" +
				"FALSE - effect of skill is applied as regular effect\n" +
				"If you want to add duration, you have to use TRUE!\n" +
				"Example: //useskill 1968 1 or //useskill 1968 1 true 1\n" +
				"Duration is in seconds, 0 means its taken from skill_template.");
			return;
		}
		
		VisibleObject target = player.getTarget();

		int skillId = 0;
		int skillLevel = 0;

		try {
			skillId = Integer.parseInt(params[0]);
			skillLevel = Integer.parseInt(params[1]);
		}
		catch (NumberFormatException e) {
			PacketSendUtility.sendMessage(player, "SkillId and skillLevel need to be an integer.");
			return;
		}

		if (target == null || !(target instanceof Creature)) {
			PacketSendUtility.sendMessage(player, "You must select a target!");
			return;
		}
		
		SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillId);

		if (skillTemplate == null) {
			PacketSendUtility.sendMessage(player, "No skill template id:" + skillId);
			return;
		}
		
		if (params.length >= 3) {
			if (params[2].equalsIgnoreCase("true")) {
				int time = 0;
				if (params.length == 4) {
					try {
						time = Integer.parseInt(params[3]);
					}
					catch (NumberFormatException e) {
						PacketSendUtility.sendMessage(player, "Time has to be integer!");
						return;
					}
				}
				if (time < 0 || time > 86400) {
					PacketSendUtility.sendMessage(player, "Time has to be in range 0 - 86400!");
					return;
				}
				
				SkillEngine.getInstance().applyEffectDirectly(skillId, player, (Creature)target, (time*1000));
				
				PacketSendUtility.sendMessage(player, "SkillId:" + skillId+" was directlz applied on target "+target.getName());
			}
			else if (params[2].equalsIgnoreCase("false")) {
				SkillEngine.getInstance().applyEffect(skillId, player, (Creature)target);
				PacketSendUtility.sendMessage(player, "SkillId:" + skillId+" was applied on target "+target.getName());
			}
			else if (params[2].equalsIgnoreCase("target")) {
				if (target.getTarget() == null || !(target.getTarget() instanceof Creature)) {
					PacketSendUtility.sendMessage(player, "Target must select some creature!");
					return;
				}
				
				this.useSkill(player, (Creature)target, (Creature)target.getTarget(), skillId, skillLevel);
				PacketSendUtility.sendMessage(player, "Target: "+target.getName()+" used skillId:" + skillId+" on its target "+target.getTarget().getName());
			}
			else {
				onFail(player, null);
				return;
			}
		}
		else {
			this.useSkill(player, player, (Creature)target, skillId, skillLevel);
			PacketSendUtility.sendMessage(player, "SkillId:" + skillId+" was used on target "+target.getName());
		}
	}

	private void useSkill(Player admin, Creature effector, Creature target, int skillId, int skillLevel) {
		Skill skill = SkillEngine.getInstance().getSkill(effector, skillId, skillLevel, target);
		if (skill != null) {
			skill.useNoAnimationSkill();
		} 
		else
			onFail(admin, null);
	}
	
	private void onFail(Player player, String message) {
		PacketSendUtility.sendMessage(player, SYNTAX + " \n" +
				"or use //useskill help.");
	}

}
