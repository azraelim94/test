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
package org.lightning.digital.game.services.toypet;

import java.util.Collection;
import java.util.List;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerPetsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Pet;
import org.lightning.digital.game.model.gameobjects.player.PetCommonData;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.common.legacy.LootRuleType;
import org.lightning.digital.game.model.templates.item.ItemUseLimits;
import org.lightning.digital.game.model.templates.item.actions.AbstractItemAction;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.model.templates.pet.FoodType;
import org.lightning.digital.game.model.templates.pet.PetFeedResult;
import org.lightning.digital.game.model.templates.pet.PetFlavour;
import org.lightning.digital.game.model.templates.pet.PetFunction;
import org.lightning.digital.game.model.templates.pet.PetFunctionType;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PET;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.item.ItemPacketService.ItemUpdateType;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author M@xx, IlBuono, xTz, Rolandas
 */
public class PetService {
	
	private static final Logger log = LoggerFactory.getLogger(PetService.class);

	public static final PetService getInstance() {
		return SingletonHolder.instance;
	}

	private PetService() {
	}

	public void renamePet(Player player, String name) {
		Pet pet = player.getPet();
		if (pet != null) {
			pet.getCommonData().setName(name);
			MySQLDataBaseLoader.get(PlayerPetsDAO.class).updatePetName(pet.getCommonData());
			PacketSendUtility.broadcastPacket(player, new SM_PET(10, pet), true);
		}
	}

	public void onPlayerLogin(Player player) {
		Collection<PetCommonData> playerPets = player.getPetList().getPets();
		if (playerPets != null && playerPets.size() > 0)
			PacketSendUtility.sendPacket(player, new SM_PET(0, playerPets));
	}

	public void removeObject(int objectId, int count, int action, Player player) {
		Item item = player.getInventory().getItemByObjId(objectId);
		if (item == null || player.getPet() == null || count > item.getItemCount())
			return;

		Pet pet = player.getPet();
		pet.getCommonData().setCancelFeed(false);
		PacketSendUtility.sendPacket(player, new SM_PET(1, action, item.getObjectId(), count, pet));
		PacketSendUtility.sendPacket(player, new SM_EMOTION(player, EmotionType.START_FEEDING, 0, player.getObjectId()));

		schedule(pet, player, item, count, action);
	}

	private void schedule(final Pet pet, final Player player, final Item item, final int count, final int action) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!pet.getCommonData().getCancelFeed())
				checkFeeding(pet, player, item, count, action);
		}, 2500);
	}

	private void checkFeeding(Pet pet, Player player, Item item, int count, int action) {
		PetCommonData commonData = pet.getCommonData();
		PetFeedProgress progress = commonData.getFeedProgress();

		if (!commonData.getCancelFeed()) {
			PetFunction func = pet.getPetTemplate().getPetFunction(PetFunctionType.FOOD);
			PetFlavour flavour = DataManager.PET_FEED_DATA.getFlavourById(func.getId());
			FoodType foodType = flavour.getFoodType(item.getItemId());
			PetFeedResult reward = null;

			if (flavour.isLovedFood(foodType, item.getItemId()) && progress.getLovedFoodRemaining() == 0)
				foodType = null;

			if (foodType != null) {
				player.getInventory().decreaseItemCount(item, 1, ItemUpdateType.DEC_PET_FOOD);
				reward = flavour.processFeedResult(progress, foodType, item.getItemTemplate().getLevel(), player
					.getCommonData().getLevel());
				if (progress.getHungryLevel() == PetHungryLevel.FULL && reward != null)
					PacketSendUtility.sendPacket(player, new SM_PET(2, action, item.getObjectId(), 0, pet));
				else
					PacketSendUtility.sendPacket(player, new SM_PET(2, action, item.getObjectId(), --count, pet));
			}
			else {
				// non eatable item
				PacketSendUtility.sendPacket(player, new SM_PET(5, action, 0, 0, pet));
				PacketSendUtility.sendPacket(player, new SM_EMOTION(player, EmotionType.END_FEEDING, 0, player.getObjectId()));
				PacketSendUtility.sendPacket(player,
					SM_SYSTEM_MESSAGE.STR_MSG_TOYPET_FEED_FOOD_NOT_LOVEFLAVOR(pet.getName(), item.getItemTemplate().getNameId()));
				return;
			}

			if (progress.getHungryLevel() == PetHungryLevel.FULL && reward != null) {
				PacketSendUtility.sendPacket(player, new SM_PET(6, action, reward.getItem(), 0, pet));
				PacketSendUtility.sendPacket(player, new SM_PET(5, action, 0, 0, pet));
				PacketSendUtility.sendPacket(player, new SM_EMOTION(player, EmotionType.END_FEEDING, 0, player.getObjectId()));
				PacketSendUtility.sendPacket(player, new SM_PET(7, action, 0, 0, pet)); // 2151591961

				ItemService.addItem(player, reward.getItem(), 1);
				commonData.scheduleRefeed(flavour.getCooldDown() * 60000);
				long refeedTime = System.currentTimeMillis() + flavour.getCooldDown() * 60000;
				commonData.setRefeedTime(refeedTime);
				MySQLDataBaseLoader.get(PlayerPetsDAO.class).setTime(player, pet.getPetId(), refeedTime);
				progress.reset();
			}
			else if (count > 0)
				schedule(pet, player, item, count, action);
			else {
				PacketSendUtility.sendPacket(player, new SM_PET(5, action, 0, 0, pet));
				PacketSendUtility.sendPacket(player, new SM_EMOTION(player, EmotionType.END_FEEDING, 0, player.getObjectId()));
			}
		}
	}

	/**
	 * Currently only scrolls are can be relocated
	 * 
	 * @param player
	 * @param targetSlot
	 * @param destinationSlot
	 */
	public void relocateDoping(Player player, int targetSlot, int destinationSlot) {
		Pet pet = player.getPet();
		if (pet == null || pet.getCommonData().getDopingBag() == null)
			return;
		int[] scrollBag = pet.getCommonData().getDopingBag().getScrollsUsed();
		int targetItem = scrollBag[targetSlot - 2];
		if (destinationSlot - 2 > scrollBag.length - 1) {
			pet.getCommonData().getDopingBag().setItem(targetItem, destinationSlot);
			PacketSendUtility.sendPacket(player, new SM_PET(0, targetItem, destinationSlot));
			pet.getCommonData().getDopingBag().setItem(0, targetSlot);
			PacketSendUtility.sendPacket(player, new SM_PET(0, 0, targetSlot));
		}
		else {
			pet.getCommonData().getDopingBag().setItem(scrollBag[destinationSlot - 2], targetSlot);
			PacketSendUtility.sendPacket(player, new SM_PET(0, scrollBag[destinationSlot - 2], targetSlot));
			pet.getCommonData().getDopingBag().setItem(targetItem, destinationSlot);
			PacketSendUtility.sendPacket(player, new SM_PET(0, targetItem, destinationSlot));
		}
	}

	public void useDoping(final Player player, int action, int itemId, int slot) {
		Pet pet = player.getPet();
		if (pet == null || pet.getCommonData().getDopingBag() == null)
			return;

		if (action < 2) { // add, replace or delete item
			pet.getCommonData().getDopingBag().setItem(itemId, slot);
			action = 0;
		}
		else if (action == 3) { // use item
			List<Item> items = player.getInventory().getItemsByItemId(itemId);
			for (;;) {
				Item useItem = items.get(0);
				ItemActions itemActions = useItem.getItemTemplate().getActions();
				
				if (!isPetItemUseAllowed(player, useItem))
				   return;
				
				ItemUseLimits limit = new ItemUseLimits();
				int useDelay = player.getItemCooldown(useItem.getItemTemplate()) / 3;
				if (useDelay < 3000)
					useDelay = 3000;
				limit.setDelayId(useItem.getItemTemplate().getUseLimits().getDelayId());
				limit.setDelayTime(useDelay);

				if (player.isItemUseDisabled(limit)) {
					final int useAction = action;
					final int useItemId = itemId;
					final int useSlot = slot;
					// schedule re-check
					ThreadPoolManager.getInstance().schedule(() -> {
						PacketSendUtility.sendPacket(player, new SM_PET(useAction, useItemId, useSlot));
					}, useDelay);
					return;
				}
				
				for (AbstractItemAction itemAction : itemActions.getItemActions()) {
					if (itemAction instanceof SkillUseAction ) {
						PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), player.getObjectId(), useItem.getObjectId(), useItem.getItemId(), 0, 1, 1, 1, 0, 15360), true);
						SkillEngine.getInstance().applyEffectDirectly(((SkillUseAction) itemAction).getSkillid(), ((SkillUseAction) itemAction).getLevel(), player, player, 0);
						player.addItemCoolDown(limit.getDelayId(), System.currentTimeMillis() + player.getItemCooldown(useItem.getItemTemplate()), player.getItemCooldown(useItem.getItemTemplate()) / 1000);
						SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(((SkillUseAction) itemAction).getSkillid());
						boolean infinite = PvpServerConfig.NEW_CHARACTERS_INFINITE_SCROLLS_AND_POTIONS;
						if(!infinite) {
							if (!player.getInventory().decreaseByItemId(itemId, 1))
								return;
						}
						else {
							if (!skillTemplate.getStack().equals("ITEM_SPEED_ATK") && !skillTemplate.getStack().equals("ITEM_SPEED_ATK")
								&& !skillTemplate.getStack().equals("ITEM_SPEED_RUN") && !skillTemplate.getStack().equals("ITEM_SPEED_BOOSTCASTINGTIME")
								&& !skillTemplate.getStack().equals("ITEM_SPEED_FLY") && !skillTemplate.getStack().equals("ITEM_SCROLL_CRITICAL_MAG") && !skillTemplate.getStack().equals("ITEM_SCROLL_CRITICAL_PHY")
								&& !skillTemplate.getStack().equals("POTION_HP_MP_70") && !skillTemplate.getStack().equals("FOOD_HPREGEN_MPREGEN")
								&& !skillTemplate.getStack().equals("ITEM_POTION_CURE_PHYSICAL") && useItem.getItemId() != 164002119 && useItem.getItemId() != 164002120
								&& useItem.getItemId() != 160001316 && useItem.getItemId() != 164002272 && useItem.getItemId() != 162000124) {
									if (!player.getInventory().decreaseByItemId(itemId, 1)) {
										return;
								}
							}
						}
						
					}
					else
						log.warn("Pet attempt to use not skill use item");
				}
				break;
			}
		}

		PacketSendUtility.sendPacket(player, new SM_PET(action, itemId, slot));

		itemId = pet.getCommonData().getDopingBag().getFoodItem();
		long totalDopes = player.getInventory().getItemCountByItemId(itemId);

		itemId = pet.getCommonData().getDopingBag().getDrinkItem();
		totalDopes += player.getInventory().getItemCountByItemId(itemId);

		int[] scrollBag = pet.getCommonData().getDopingBag().getScrollsUsed();
		for (int i = 0; i < scrollBag.length; i++) {
			if (scrollBag[i] != 0)
				totalDopes += player.getInventory().getItemCountByItemId(scrollBag[i]);
		}

		if (totalDopes == 0) {
			pet.getCommonData().setIsBuffing(false);
			PacketSendUtility.sendPacket(player, new SM_PET(1, false));
		}
	}
	
	private boolean isPetItemUseAllowed(Player player, Item item) {
	   //TODO: more restrictions?
	   if (item.getItemTemplate().hasAreaRestriction()) {
			ZoneName restriction = item.getItemTemplate().getUseArea();
			if (restriction != null && !player.isInsideItemUseZone(restriction)) {
				return false;
			}
		}
		return true;
	}

	public void activateLoot(Player player, boolean activate) {
		if (player.getPet() == null)
			return;

		if (activate) {
			if (player.isInTeam()) {
				LootRuleType lootType = player.getLootGroupRules().getLootRule();
				if (lootType == LootRuleType.FREEFORALL) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LOOTING_PET_MESSAGE03);
					return;
				}
			}
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LOOTING_PET_MESSAGE01);
		}
		player.getPet().getCommonData().setIsLooting(activate);
		PacketSendUtility.sendPacket(player, new SM_PET(activate));
	}

	private static class SingletonHolder {

		protected static final PetService instance = new PetService();
	}

}
