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

import java.util.Map.Entry;

import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_UPDATE_PLAYER_APPEARANCE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.playerSet.EquipmentSet;
import org.lightning.digital.game.services.custom.playerSet.PlayerEquipmentSetService;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("sets")
public class SetsPlayerCommandHandler extends GeneralPlayerCommandHandler {

	private static final StringBuilder SYNTAX = new StringBuilder();
	static {
		SYNTAX.append("SYNTAX:\n");
		SYNTAX.append(".sets list\n");
		SYNTAX.append(".sets load <name>\n");
		SYNTAX.append(".sets create <name>\n");
		SYNTAX.append(".sets delete <name>");
	}
	
	@Override
	public void execute(Player player, String... params) {
		try {
			switch (params[0]) {
			case "list":
				getSetList(player);
				break;
			case "load":
				loadSet(player, params[1]);
				break;
			case "create":
				sendCreatingDialog(player, params[1]);
				break;
			case "delete":
				sendDeleteDialog(player, params[1]);
				break;
			}
		} catch (Exception e) {
			TranslationService.getInstance().sendColorMessage(player, Color.INFO, SYNTAX.toString(), SYNTAX.toString());
		}
	}

	public void loadSet(Player player, String name) {
		if(!PlayerEquipmentSetService.getInstance().canUse(player)) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,  
					"Невозможно использовать чаще чем раз в 1 секунду.",
					"Cannot be used more than once every 1 second.",
					"不能使用超过一次每3秒。");
			return;
		}
		
		if(player.isInState(CreatureState.FLYING) || player.isInState(CreatureState.FLIGHT_TELEPORT) || player.isInState(CreatureState.DEAD)
				|| player.isInState(CreatureState.PRIVATE_SHOP) || player.isInState(CreatureState.LOOTING) ||
				player.isInState(CreatureState.GLIDING) || player.isCasting()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, 
					"Невозможно использовать в текущем состоянии.", 
					"Cannot be used in the current state.");
			return;
		}
		
		if (player.getEffectController().isInAnyAbnormalState(AbnormalState.CANT_ATTACK_STATE)) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,  
					"Невозможно использовать находясь под эффектами запрещающими атаковать.",
					"Cannot be used while under the effects of prohibiting the attack.");
			 return;
		}
		
		if(name == null || name.isEmpty()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Вы должны указать имя набора.");
			return;
		}

		if(!player.getEquipmentSets().containsKey(name)) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Набора с таким именем: '" + name + "' не существует.");
			return;
		}
		
		boolean success = false;
		
		for(Item item : player.getEquipment().getEquippedItemsWithoutStigma()) {
			if(item.getItemTemplate().getItemGroup() != null && item.getItemTemplate().getItemGroup() == ItemGroup.POWER_SHARDS)
				continue;
			ItemSlot slot = ItemSlot.getSlotFor(item.getEquipmentSlot());
			
			if(slot != null && (slot == ItemSlot.MAIN_OFF_HAND || slot == ItemSlot.SUB_OFF_HAND))
				continue;
			player.getEquipment().unEquipItem(item.getObjectId(), item.getEquipmentSlot());
		}
		
		for(Entry<Integer, Integer> k : player.getEquipmentSets().get(name).getSet().entrySet()) {
			Item item = player.getInventory().getItemByObjId(k.getValue());
				if (item != null) {
					success = true;
					player.getEquipment().equipItem(k.getValue(), k.getKey());
				}
		}
		if(success) {
			PacketSendUtility.broadcastPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), player.getEquipment().getEquippedForApparence()), true);
			TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL,  "Набор: '" + name + "' успешно надет.", "Set: '"+ name + "' successfully put on.");
			PlayerEquipmentSetService.getInstance().addCoolDownUse(player);
		}
		else {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,  
					"В Вашем инвентаре нет отсутствуют какие-либо предметы из сета: '" + name + "'.",
					"Your inventory does not contain any items from the set: '" + name + "'.");
		}
	}

	private void getSetList(Player player) {
		StringBuilder result = new StringBuilder();
		for (Entry<String, EquipmentSet> e : player.getEquipmentSets().entrySet()) {
			result.append("--- " + e.getKey() + "\n");
		}
		if (result.toString().equals("")) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "У Вас нет никаких наборов.", "You don't have any sets.");
		} else {
			TranslationService.getInstance().sendColorMessage(player, Color.SCARLET, "Список Ваших наборов:", "A list of Your sets:");
			TranslationService.getInstance().sendColorMessage(player, Color.SCARLET, result.toString());
		}
	}
	
	private void sendDeleteDialog(Player player, String name) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				if (name == null || name.isEmpty()) {
					TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Вы должны указать имя набора.",  "You must specify a name for the set.");
					return;
				}
				if (!player.getEquipmentSets().containsKey(name)) {
					TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Набора с таким именем: '" + name + "' не существует.", "There is no set with this name: '" + name + "'.");
					return;
				}
				if (PlayerEquipmentSetService.getInstance().deleteSet(player, name)) {
					TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL, "Набор: '" + name + "' успешно удален.", "Set: '" + name + "' removed successfully.");
				}
				return;
			}
			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL, "Вы отменили удаление набора.", "You cancel the removal set.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if(player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, "Вы действительно хотите удалить набор '" + name + "'?"));
			else
				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, "Do you really want to delete set '" + name + "'?"));
			return;
		}
	}
	
	private void sendCreatingDialog(Player player, String name) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				if(name == null || name.isEmpty()) {
					TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Вы должны ввести имя набора.", "You must enter a name for the set.");
					return;
				}
				if (player.getEquipmentSets().containsKey(name)) {
					TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Набор с таким именем: '" + name + "' уже существует.", "A set with this name: '" + name + "' already exists.");
					return;
				}
				if (PlayerEquipmentSetService.getInstance().createSet(player, name)) {
					TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL, "Набор: '" + name + "' успешно создан.",  "Set: '" + name + " ' successfully created.");
				}
				return;
			}
			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL, "Вы отменили создание набора.",
						"You canceled the creation of the set.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if(player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, "Вы действительно хотите создать набор '" + name + "'?"));
			else
				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, "Do you really want to create set '" + name + "'?"));
			return;
		}
	}
}
