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
package org.lightning.digital.game.handlers.playerCommand;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerSkillListDAO;
import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerService;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("fix")
public class FixPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax: .fix <name>";


	@Override
	public void execute(Player player, String... params) {
		if(params == null || params.length == 0) {
			TranslationService.getInstance().sendMessage(player, SYNTAX);
			return;
		}
		String name = params[0];
		if(name.equals(player.getName())) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Невозможно использовать на этом персонаже.", "Cannot be used on this character.");
			return;
		}
		PlayerAccountData playerAccountData = null;
		for(PlayerAccountData p : player.getPlayerAccount().getSortedAccountsList()) {
			if(p.getPlayerCommonData().getName().equals(name)) {
				playerAccountData = p;
			}
		}
		if(playerAccountData == null) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Персонаж отсутствует на Вашем аккаунте.", "The character is missing from Your account.");
			return;
		}
		
		Player character = PlayerService.getPlayer(playerAccountData.getPlayerCommonData().getPlayerObjId(), player.getPlayerAccount());
		if (character.isInPrison()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, 
					"Ошибка! Персонаж находится в тюрьме..",
					"Error! The character is in prison..",
					"错误！ 角色在监狱里。.");
			return;
		}
		TeleportService2.moveToBindLocation(character, false);
		for(Item item : character.getEquipment().getEquippedItems()) {
			if(item.getItemTemplate().isStigma())
				continue;
			item.setEquipped(false);
			if(item.getBuffSkill() != 0) {
				character.getSkillList().removeSkill(item.getBuffSkill());
			}
			MySQLDataBaseLoader.get(InventoryDAO.class).store(item, character);
		}
		MySQLDataBaseLoader.get(PlayerSkillListDAO.class).storeSkills(character);
		MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(character);
		character = null;
		TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Исправления персонажа прошло успешно.", "Correction of the character was successful.");
	}
	
}
