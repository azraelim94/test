/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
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
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.configs.main.EnchantsConfig;
import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.model.templates.item.ItemQuality;
import org.lightning.digital.game.model.templates.item.Stigma;
import org.lightning.digital.game.model.templates.item.StigmaSkill;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_ACTIVATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.services.trade.PricesService;
import org.lightning.digital.game.skillengine.model.SkillLearnTemplate;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 */
public class StigmaService {

	private static final Logger log = LoggerFactory.getLogger(StigmaService.class);

	private static String clearName(String itemName) {
		String[] splits = itemName.split(" ");
		String newName = "";
		for (int i = 0; i < (splits.length - 1); i++) {
			newName += splits[i];
		}
		return newName;
	}

	public static boolean notifyEquipAction(Player player, Item resultItem, long slot) {	
		if (resultItem.getItemTemplate().isStigma()) {
			Stigma stigmaInfo = resultItem.getItemTemplate().getStigma();
			int stigmaLevel = resultItem.getEnchantLevel();

			if (stigmaInfo == null) {
				log.warn("Stigma info missing for item: " + resultItem.getItemTemplate().getTemplateId());
				return false;
			}
			String rsultItemName = clearName(resultItem.getItemName());
			if (ItemSlot.isRegularStigma(slot)) {
				boolean replace = false;
				for (Item i : player.getEquipment().getEquippedItemsRegularStigma()) {
					if (i.getEquipmentSlot() == slot) {
						if (!clearName(i.getItemName()).equals(rsultItemName)) {
							return false;
						}
						if (!notifyUnequipAction(player, i, true)) {
							return false;
						}
						replace = true;
						break;
					}
				}
				// check the number of stigma wearing
				if (!replace && getPossibleStigmaCount(player) <= player.getEquipment().getEquippedItemsRegularStigma().size()) {
					AuditLogger.info(player, "Possible client hack stigma count big :O");
					return false;
				}

			}
			else if (ItemSlot.isAdvancedStigma(slot)) {
				boolean replace = false;
				for (Item i : player.getEquipment().getEquippedItemsAdvencedStigma()) {
					if (i.getEquipmentSlot() == slot) {
						if (!clearName(i.getItemName()).equals(rsultItemName)) {
							return false;
						}
						if (!notifyUnequipAction(player, i, true)) {
							return false;
						}
						replace = true;
						break;
					}
				}
				// check the number of advanced stigma wearing
				if (!replace && getPossibleAdvencedStigmaCount(player) <= player.getEquipment().getEquippedItemsAdvencedStigma().size()) {
					AuditLogger.info(player, "Possible client hack advanced stigma count big :O");
					return false;
				}
			}

			if (resultItem.getItemTemplate().isClassSpecific(player.getCommonData().getPlayerClass()) == false) {
				AuditLogger.info(player, "Possible client hack not valid for class.");
				return false;
			}
			
			long kinahcount = 25000;
			
			// Sets the price for equipping stigma during mission in Space of Destiny [ID: 320070000] and Sliver of darkness [ID: 310070000]
			if ((player.getRace() == Race.ASMODIANS && player.getWorldId() == 320070000) || (player.getRace() == Race.ELYOS && player.getWorldId() == 310070000)) {
				kinahcount = 1000;
			}
			
			if (resultItem.getItemTemplate().getItemQuality().equals(ItemQuality.LEGEND))
				kinahcount = 50000;
			if (resultItem.getItemTemplate().getItemQuality().equals(ItemQuality.UNIQUE))
				kinahcount = 100000;

			double priceRate = PricesService.getGlobalPrices(player.getRace()) * .01;
			double taxRate = PricesService.getTaxes(player.getRace()) * .01;
			int price = (int) (kinahcount * priceRate * taxRate);
		
			if (!player.getInventory().tryDecreaseKinah(price)) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_STIGMA_NOT_ENOUGH_MONEY);
				return false;
			}

			addStigmaSkills(player, stigmaInfo, stigmaLevel);
		}
		return true;
	}

	public static boolean notifyUnequipAction(Player player, Item resultItem, boolean replace) {
		if (resultItem.getItemTemplate().isStigma()) {
			Stigma stigmaInfo = resultItem.getItemTemplate().getStigma();
			int stigmaLevel = resultItem.getEnchantLevel();
			if (!replace) {
				for (Item item : player.getEquipment().getEquippedItemsAllStigma()) {
					Stigma si = item.getItemTemplate().getStigma();
					if (resultItem == item || si == null)
						continue;
				}
			}
			// TOGLE skill deactivation
			for (StigmaSkill stigma : stigmaInfo.getSkills(stigmaLevel)) {
				SkillTemplate skill = DataManager.SKILL_DATA.getSkillTemplate(stigma.getSkillId());
				if (skill.isToggle() ) { //&& skill.isActive()
					PacketSendUtility.sendPacket(player, new SM_SKILL_ACTIVATION(stigma.getSkillId(), false));
				}
			}
			removeStigmaSkills(player, stigmaInfo, stigmaLevel, true);
		}
		return true;
	}

	/**
	 * @param player
	 */
	public static void onPlayerLogin(Player player) {
		List<Item> equippedStigmas = player.getEquipment().getEquippedItemsAllStigma();
			for(Item stigma : equippedStigmas){
			//check for double stigmas equipped into the same slot
			for(Item checkStigma : player.getEquipment().getEquippedItemsAllStigma()){
				if (checkStigma.getEquipmentSlot() == stigma.getEquipmentSlot() && checkStigma != stigma) {
					player.getEquipment().unEquipItem(stigma.getObjectId(), stigma.getEquipmentSlot(), false);
					log.warn("unequipped double Stigma in the same slot : " + stigma.getItemTemplate().getTemplateId() + " player:" + player.getName());
				}
			}
			if (stigma.getItemTemplate().isStigma()) {
				if (!isPossibleEquippedStigma(player, stigma)) {
					AuditLogger.info(player, "Possible client hack stigma count big :O");
					player.getEquipment().unEquipItem(stigma.getObjectId(), stigma.getEquipmentSlot(), false);
					continue;
				}

				Stigma stigmaInfo = stigma.getItemTemplate().getStigma();

				if (stigmaInfo == null) {
					log.warn("Stigma info missing for item: " + stigma.getItemTemplate().getTemplateId());
					player.getEquipment().unEquipItem(stigma.getObjectId(), stigma.getEquipmentSlot(), false);
					continue;
				}
				if (stigma.getItemTemplate().isClassSpecific(player.getCommonData().getPlayerClass()) == false) {
					AuditLogger.info(player, "Possible client hack not valid for class.");
					player.getEquipment().unEquipItem(stigma.getObjectId(), stigma.getEquipmentSlot(), false);
					continue;
				}
			}		
			else {
				// check for deleted/broken stigmas
				player.getEquipment().unEquipItem(stigma.getObjectId(), stigma.getEquipmentSlot(), false);
				log.warn("unequipped broken Stigma : " + stigma.getItemTemplate().getTemplateId() + " player:" + player.getName());
			}

		}

		for (Item item : player.getEquipment().getEquippedItemsAllStigma()) {
			if (item.getItemTemplate().isStigma()) {
				Stigma stigmaInfo = item.getItemTemplate().getStigma();
				int stigmaLevel = item.getEnchantLevel();
				if (stigmaInfo == null) {
					log.warn("Stigma info missing for item: " + item.getItemTemplate().getTemplateId());
					return;
				}
				
				for (StigmaSkill rs : stigmaInfo.getSkills(stigmaLevel)) {
					player.getSkillList().addStigmaSkill(player, getStigmaLearnSkillsById(rs.getSkillId(), rs.getSkillLvl(), player, false), false);
				}
			}
		}
		
		if (isLinkedStigmaAvailable(player))
			addLinkedStigmaSkills(player, false);

	}

	private static List<StigmaSkill> getStigmaLearnSkillsById(int stigmaSkillId, int stigmaLevel, Player player, boolean remove) {
		List<StigmaSkill> sSkills= new ArrayList<StigmaSkill>();
		if (player != null &&  stigmaSkillId > 0) {
			SkillLearnTemplate[] templates = DataManager.SKILL_TREE_DATA.getStigmaSkillsForSkill(stigmaSkillId,	player.getPlayerClass(), (remove ? 65 : player.getLevel()), player.getRace());
			if (templates.length > 0){
				for (SkillLearnTemplate template : templates) {
					sSkills.add(new StigmaSkill(stigmaLevel + 1, template.getSkillId(), template.isLinkedStigma()));
				}
			}
		}
		return sSkills;
	}

	public static List<StigmaSkill> getMissingStigmaSkills(Player player) {
		List<StigmaSkill> missingStigmaSkills= new ArrayList<StigmaSkill>();
		if (player != null && player.getEquipment() != null) {
			for (Item item : player.getEquipment().getEquippedItemsAllStigma()) {
				if (item.getItemTemplate().isStigma()) {
					Stigma stigmaInfo = item.getItemTemplate().getStigma();
					int stigmaLevel = item.getEnchantLevel();
					for (StigmaSkill rs : stigmaInfo.getSkills(stigmaLevel)) {
						for (StigmaSkill sk : getStigmaLearnSkillsById(rs.getSkillId(), rs.getSkillLvl(), player, false)) {
							if (!player.getSkillList().isSkillPresent(sk.getSkillId())) {
								missingStigmaSkills.add(sk);
							}
						}
					}
				}
			}
		}
		return missingStigmaSkills;
	}
	
	public static boolean isLinkedStigmaAvailable (Player player) {
		if (player != null) {
			if (player.getEquipment().getEquippedItemsAllStigma().size() < 6)
				return false;
			for(Item stigma : player.getEquipment().getEquippedItemsAllStigma()) {
				if (!stigma.isStigmaChargeable())
					return false;
			}
			return true;
		}
		return false;
	}
	
	public static void removeLinkedStigmaSkills(Player player) {
		boolean sendRemoveMsg = false;
		int level = player.getSkillList().getLinkedStigmaSkills().length;
		for (PlayerSkillEntry sSkill : player.getSkillList().getLinkedStigmaSkills()) {
			SkillLearnService.removeSkill(player, sSkill.getSkillId());
			if (!sendRemoveMsg) {
				int nameId = DataManager.SKILL_DATA.getSkillTemplate(sSkill.getSkillId()).getNameId();
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_STIGMA_DELETE_HIDDEN_SKILL(nameId, level));
				sendRemoveMsg = true;
			}
		}
	}

	public static void addLinkedStigmaSkills(Player player, boolean isNew) {
		if (player != null) {
			int skillId = getLinkedStigmaLearnSkill(player);
			int skillLevel = getLinkedStigmaSkillLevel(player);
			if (skillId > 0) {
				player.getSkillList().addLinkedStigmaSkill(player, getStigmaLearnSkillsById(skillId, skillLevel, player, false), isNew);
			}
		}
	}
	
	private static int getLinkedStigmaLearnSkill(Player player) {
		// references: http://aion.mouseclic.com/beta/stigma.php
		if (player != null) {
			switch (player.getPlayerClass()) {
			case GLADIATOR:
				if (isEquipped(player, 140001119) || isEquipped(player, 140001314)) {
					if (((isEquipped(player, 140001106) || isEquipped(player, 140001301)) && (isEquipped(player, 140001108) || isEquipped(player, 140001303)))
							|| ((isEquipped(player, 140001106) || isEquipped(player, 140001106)) && (isEquipped(player, 140001107) || isEquipped(player, 140001302)))
							|| ((isEquipped(player, 140001108) || isEquipped(player, 140001303)) && (isEquipped(player, 140001107) || isEquipped(player, 140001302)))) {
						return 643; // Unraveling Assault
					}
				}
				if (isEquipped(player, 140001118) || isEquipped(player, 140001313)) {
					if (((isEquipped(player, 140001104) || isEquipped(player, 140001299)) && (isEquipped(player, 140001103) || isEquipped(player, 140001298)))
							|| ((isEquipped(player, 140001104) || isEquipped(player, 140001299)) && (isEquipped(player, 140001105) || isEquipped(player, 140001300)))
							|| ((isEquipped(player, 140001103) || isEquipped(player, 140001298)) && (isEquipped(player, 140001105) || isEquipped(player, 140001300)))) {
						return 731; // Wind Lance
					}
				}
				if (player.getRace().equals(Race.ASMODIANS)) {
					return 661; // Battle Banner
				} else {
					return 662; // Battle Banner
				}
			case TEMPLAR:
				if (isEquipped(player, 140001134) || isEquipped(player, 140001329)) {
					if (((isEquipped(player, 140001122) || isEquipped(player, 140001317)) && (isEquipped(player, 140001120) || isEquipped(player, 140001315)))
							|| ((isEquipped(player, 140001122) || isEquipped(player, 140001317)) && (isEquipped(player, 140001125) || isEquipped(player, 140001320)))
							|| ((isEquipped(player, 140001120) || isEquipped(player, 140001315)) && (isEquipped(player, 140001125) || isEquipped(player, 140001320)))) {
						return 2921; // Invigorating Strike
					}
				}
				if (isEquipped(player, 140001135) || isEquipped(player, 140001330)) {
					if (((isEquipped(player, 140001123) || isEquipped(player, 140001318)) && (isEquipped(player, 140001124) || isEquipped(player, 140001319)))
							|| ((isEquipped(player, 140001123) || isEquipped(player, 140001318)) && (isEquipped(player, 140001121) || isEquipped(player, 140001316)))
							|| ((isEquipped(player, 140001124) || isEquipped(player, 140001319)) && (isEquipped(player, 140001121) || isEquipped(player, 140001316)))) {								
						return 2918; // Shield of Vengeance
					}
				}
				return 2917; // Eternal Denial
			case ASSASSIN:
				if (isEquipped(player, 140001152) || isEquipped(player, 140001347)) {
					if (((isEquipped(player, 140001138) || isEquipped(player, 140001333)) && (isEquipped(player, 140001139) || isEquipped(player, 140001334)))
							|| ((isEquipped(player, 140001138) || isEquipped(player, 140001333)) && (isEquipped(player, 140001141) || isEquipped(player, 140001336)))
							|| ((isEquipped(player, 140001139) || isEquipped(player, 140001334)) && (isEquipped(player, 140001141) || isEquipped(player, 140001336)))) {	
						return 3238; // Shimmerbomb
					}
				}
				if (isEquipped(player, 140001151) || isEquipped(player, 140001346)) {
					if (((isEquipped(player, 140001136) || isEquipped(player, 140001331)) && (isEquipped(player, 140001140) || isEquipped(player, 140001335)))
							|| ((isEquipped(player, 140001136) || isEquipped(player, 140001331)) && (isEquipped(player, 140001137) || isEquipped(player, 140001332)))
							|| ((isEquipped(player, 140001140) || isEquipped(player, 140001335)) && (isEquipped(player, 140001137) || isEquipped(player, 140001332)))) {	
						return 3241; // Fangdrop Stab
					}
				}
				return 3244; // Explosive Rebranding
			case RANGER:
				if (isEquipped(player, 140001172) || isEquipped(player, 140001367)) {
					if (((isEquipped(player, 140001155) || isEquipped(player, 140001350)) && (isEquipped(player, 140001157) || isEquipped(player, 140001352)))
							|| ((isEquipped(player, 140001155) || isEquipped(player, 140001350)) && (isEquipped(player, 140001153) || isEquipped(player, 140001348)))
							|| ((isEquipped(player, 140001157) || isEquipped(player, 140001352)) && (isEquipped(player, 140001153) || isEquipped(player, 140001348)))) {
						return 1008; // Ripthread Shot
					}
				}
				if (isEquipped(player, 140001173) || isEquipped(player, 140001368)) {
					if (((isEquipped(player, 140001154) || isEquipped(player, 140001349)) && (isEquipped(player, 140001158) || isEquipped(player, 140001353)))
							|| ((isEquipped(player, 140001154) || isEquipped(player, 140001349)) && (isEquipped(player, 140001156) || isEquipped(player, 140001351)))
							|| ((isEquipped(player, 140001158) || isEquipped(player, 140001353)) && (isEquipped(player, 140001156) || isEquipped(player, 140001351)))) {
						return 938; // Night Haze
					}
				}
				if (player.getRace() == Race.ASMODIANS) {
					return 1064; // Staggering Trap
				} else {
					return 1063;
				}
			case SORCERER:
				if (isEquipped(player, 140001191) || isEquipped(player, 140001386)) {
					if (((isEquipped(player, 140001174) || isEquipped(player, 140001369)) && (isEquipped(player, 140001181) || isEquipped(player, 140001376)))
							|| ((isEquipped(player, 140001174) || isEquipped(player, 140001369)) && (isEquipped(player, 140001178) || isEquipped(player, 140001373)))
							|| ((isEquipped(player, 140001181) || isEquipped(player, 140001376)) && (isEquipped(player, 140001178) || isEquipped(player, 140001373)))) {
						return 1342; // Slumberswept Wind
					}
				}
				if (isEquipped(player, 140001192) || isEquipped(player, 140001387)) {
					if (((isEquipped(player, 140001176) || isEquipped(player, 140001371)) && (isEquipped(player, 140001177) || isEquipped(player, 140001372)))
							|| ((isEquipped(player, 140001176) || isEquipped(player, 140001371)) && (isEquipped(player, 140001184) || isEquipped(player, 140001379)))
							|| ((isEquipped(player, 140001176) || isEquipped(player, 140001371)) && (isEquipped(player, 140001185) || isEquipped(player, 140001380)))	
							|| ((isEquipped(player, 140001177) || isEquipped(player, 140001372)) && (isEquipped(player, 140001184) || isEquipped(player, 140001379)))
							|| ((isEquipped(player, 140001177) || isEquipped(player, 140001372)) && (isEquipped(player, 140001185) || isEquipped(player, 140001380)))) {
						return 1542; // Aetherblaze
					}
				}
				return 1420; // Repulsion Field
			case SPIRIT_MASTER:
				if (isEquipped(player, 140001209) || isEquipped(player, 140001404)) {
					if (((isEquipped(player, 140001195) || isEquipped(player, 140001390)) && (isEquipped(player, 140001193) || isEquipped(player, 140001388)))
							|| ((isEquipped(player, 140001195) || isEquipped(player, 140001390)) && (isEquipped(player, 140001194) || isEquipped(player, 140001389)))
							|| ((isEquipped(player, 140001193) || isEquipped(player, 140001388)) && (isEquipped(player, 140001194) || isEquipped(player, 140001389)))) {
						return 3543; // Spirit's Empowerment
					}
				}
				if (isEquipped(player, 140001210) || isEquipped(player, 140001405)) {
					if (((isEquipped(player, 140001199) || isEquipped(player, 140001394)) && (isEquipped(player, 140001196) || isEquipped(player, 140001391)))
							|| ((isEquipped(player, 140001199) || isEquipped(player, 140001394)) && (isEquipped(player, 140001197) || isEquipped(player, 140001392)))
							|| ((isEquipped(player, 140001199) || isEquipped(player, 140001394)) && (isEquipped(player, 140001198) || isEquipped(player, 140001393)))
							|| ((isEquipped(player, 140001196) || isEquipped(player, 140001391)) && (isEquipped(player, 140001197) || isEquipped(player, 140001392)))
							|| ((isEquipped(player, 140001196) || isEquipped(player, 140001391)) && (isEquipped(player, 140001198) || isEquipped(player, 140001393)))) {
						return 3549; // Command: Absorb Wounds
					}
				}
				return 3851; // Blood Funnel
			case CLERIC:
				if (isEquipped(player, 140001246) || isEquipped(player, 140001441)) {
					if (((isEquipped(player, 140001234) || isEquipped(player, 140001429)) && (isEquipped(player, 140001232) || isEquipped(player, 140001427)))
							|| ((isEquipped(player, 140001234) || isEquipped(player, 140001429)) && (isEquipped(player, 140001233) || isEquipped(player, 140001428)))
							|| ((isEquipped(player, 140001235) || isEquipped(player, 140001430)) && (isEquipped(player, 140001232) || isEquipped(player, 140001427)))
							|| ((isEquipped(player, 140001235) || isEquipped(player, 140001430)) && (isEquipped(player, 140001233) || isEquipped(player, 140001428)))
							|| ((isEquipped(player, 140001232) || isEquipped(player, 140001427)) && (isEquipped(player, 140001233) || isEquipped(player, 140001428)))) {	
						return 3934; // Restoration Relief
					}
				}
				if (isEquipped(player, 140001245) || isEquipped(player, 140001440)) {
					if (((isEquipped(player, 140001229) || isEquipped(player, 140001424)) && (isEquipped(player, 140001228) || isEquipped(player, 140001423)))
							|| ((isEquipped(player, 140001229) || isEquipped(player, 140001424)) && (isEquipped(player, 140001230) || isEquipped(player, 140001425)))
							|| ((isEquipped(player, 140001229) || isEquipped(player, 140001424)) && (isEquipped(player, 140001231) || isEquipped(player, 140001426)))
							|| ((isEquipped(player, 140001230) || isEquipped(player, 140001425)) && (isEquipped(player, 140001228) || isEquipped(player, 140001423)))
							|| ((isEquipped(player, 140001231) || isEquipped(player, 140001426)) && (isEquipped(player, 140001228) || isEquipped(player, 140001423)))) {
						return 4169; // Judge's Edict
					}
				}
				if (player.getRace() == Race.ASMODIANS) {
					return 3911; // Summon Vexing Energy
				} else {
					return 3910;
				}
			case CHANTER:
				if (isEquipped(player, 140001226) || isEquipped(player, 140001421)) {
					if (((isEquipped(player, 140001212) || isEquipped(player, 140001407)) && (isEquipped(player, 140001213) || isEquipped(player, 140001408)))
							|| ((isEquipped(player, 140001212) || isEquipped(player, 140001407)) && (isEquipped(player, 140001211) || isEquipped(player, 140001406)))
							|| ((isEquipped(player, 140001213) || isEquipped(player, 140001408)) && (isEquipped(player, 140001211) || isEquipped(player, 140001406)))) {
						return 1909; // Word of Instigation
					}
				}
				if (isEquipped(player, 140001227) || isEquipped(player, 140001422)) {
					if (((isEquipped(player, 140001214) || isEquipped(player, 140001409)) && (isEquipped(player, 140001216) || isEquipped(player, 140001411)))
							|| ((isEquipped(player, 140001214) || isEquipped(player, 140001409)) && (isEquipped(player, 140001215) || isEquipped(player, 140001410)))
							|| ((isEquipped(player, 140001216) || isEquipped(player, 140001411)) && (isEquipped(player, 140001215) || isEquipped(player, 140001410)))) {
						return 1903; // Resonant Strike
					}
				}
				return 1906; // Debilitating Incantation
			case RIDER:
				if (isEquipped(player, 140001279) || isEquipped(player, 140001474)) {
					if (((isEquipped(player, 140001264) || isEquipped(player, 140001459)) && (isEquipped(player, 140001269) || isEquipped(player, 140001464)))
							|| ((isEquipped(player, 140001264) || isEquipped(player, 140001459)) && (isEquipped(player, 140001265) || isEquipped(player, 140001460)))
							|| ((isEquipped(player, 140001269) || isEquipped(player, 140001464)) && (isEquipped(player, 140001265) || isEquipped(player, 140001460)))) {
						return 2858; // Explosive Exhaust
					}
				}
				if (isEquipped(player, 140001280) || isEquipped(player, 140001475)) {
					if (((isEquipped(player, 140001266) || isEquipped(player, 140001461)) && (isEquipped(player, 140001268) || isEquipped(player, 140001463)))
							|| ((isEquipped(player, 140001266) || isEquipped(player, 140001461)) && (isEquipped(player, 140001267) || isEquipped(player, 140001462)))
							|| ((isEquipped(player, 140001268) || isEquipped(player, 140001463)) && (isEquipped(player, 140001267) || isEquipped(player, 140001462)))) {
						return 2863; // Powerspike Trigger
					}
				}
				return 2851; // Nerve Pulse
			case GUNNER:
				if (isEquipped(player, 140001262) || isEquipped(player, 140001457)) {
					if (((isEquipped(player, 140001249) || isEquipped(player, 140001444)) && (isEquipped(player, 140001247) || isEquipped(player, 140001442)))
							|| ((isEquipped(player, 140001249) || isEquipped(player, 140001444)) && (isEquipped(player, 140001248) || isEquipped(player, 140001443)))
							|| ((isEquipped(player, 140001247) || isEquipped(player, 140001442)) && (isEquipped(player, 140001248) || isEquipped(player, 140001443)))) {
						return 2370; // Pursuit Stance
					}
				}
				if (isEquipped(player, 140001263) || isEquipped(player, 140001458)) {
					if (((isEquipped(player, 140001251) || isEquipped(player, 140001446)) && (isEquipped(player, 140001252) || isEquipped(player, 140001252)))
							|| ((isEquipped(player, 140001251) || isEquipped(player, 140001446)) && (isEquipped(player, 140001250) || isEquipped(player, 140001445)))
							|| ((isEquipped(player, 140001252) || isEquipped(player, 140001447)) && (isEquipped(player, 140001250) || isEquipped(player, 140001445)))) {
						return 2377; // Sequential Fire
					}
				}
				return 2382; // Pulverizer Cannon
			case BARD:
				if (isEquipped(player, 140001297) || isEquipped(player, 140001492)) {
					if (((isEquipped(player, 140001285) || isEquipped(player, 140001480)) && (isEquipped(player, 140001283) || isEquipped(player, 140001478)))
							|| ((isEquipped(player, 140001285) || isEquipped(player, 140001480)) && (isEquipped(player, 140001286) || isEquipped(player, 140001481)))
							|| ((isEquipped(player, 140001283) || isEquipped(player, 140001478)) && (isEquipped(player, 140001286) || isEquipped(player, 140001481)))) {
						return 4483; // Purging Paean
					}
				}
				if (isEquipped(player, 140001296) || isEquipped(player, 140001491)) {
					if (((isEquipped(player, 140001281) || isEquipped(player, 140001476)) && (isEquipped(player, 140001284) || isEquipped(player, 140001479)))
							|| ((isEquipped(player, 140001281) || isEquipped(player, 140001476)) && (isEquipped(player, 140001282) || isEquipped(player, 140001477)))
							|| ((isEquipped(player, 140001284) || isEquipped(player, 140001479)) && (isEquipped(player, 140001282) || isEquipped(player, 140001477)))) {
						return 4480; // Blazing Requiem
					}
				}
				return 4566; // Delusional Dirge
			}
		}
		return 0;
	}
	
	private static int getLinkedStigmaSkillLevel(Player player) {
		int stigmaLevel = EnchantsConfig.MAX_STIGMA_LEVEL;
		for(Item item : player.getEquipment().getEquippedItemsAllStigma()) {
			if(item.getEnchantLevel() < stigmaLevel)
				stigmaLevel = item.getEnchantLevel();
		}
		return stigmaLevel;
	}

	public static boolean isEquipped (Player player, int itemId) {
		if (player.getEquipment().getEquippedItemsByItemId(itemId)!= null)
			return player.getEquipment().getEquippedItemsByItemId(itemId).size() > 0;
		return false;
	}

	/**
	 * Get the number of available Stigma
	 *
	 * @param player
	 * @return
	 */
	private static int getPossibleStigmaCount(Player player) {
		if (player == null)
			return 0;

		int playerLevel = player.getLevel();
		boolean isCompleteQuest = isCompleteQuest(player);
		if (isCompleteQuest) {
			if (playerLevel < 30)
				return 1;
			else if (playerLevel < 40)
				return 2;
			else
				return 3;
		}
		return 0;
	}

	private static boolean isCompleteQuest(Player player) {
		/*
		 * Stigma Quest Elyos: 1929, Asmodians: 2900
		 */
		boolean isCompleteQuest = false;

		if (player.getRace() == Race.ELYOS) {
			QuestState qs = player.getQuestStateList().getQuestState(1929);
			if(qs != null)
				isCompleteQuest = player.isCompleteQuest(1929) || (qs.getStatus() == QuestStatus.START && qs.getQuestVars().getQuestVars() == 98);
			else
				isCompleteQuest = player.isCompleteQuest(1929);
		}
		else {
			QuestState qs = player.getQuestStateList().getQuestState(2900);
			if(qs != null)
				isCompleteQuest = player.isCompleteQuest(2900) || (qs.getStatus() == QuestStatus.START && qs.getQuestVars().getQuestVars() == 99);
			else
				isCompleteQuest = player.isCompleteQuest(2900);
		}

		return isCompleteQuest;
	}

	/**
	 * Get the number of available Advanced Stigma
	 *
	 * @param player
	 * @return
	 */
	private static int getPossibleAdvencedStigmaCount(Player player) {

		if (player == null)
			return 0;

		int playerLevel = player.getLevel();
		boolean isCompleteQuest = isCompleteQuest(player);
		if (isCompleteQuest) {
			if (playerLevel >= 55) {
				return 3;
			}
			else if (playerLevel >= 50) {
				return 2;
			}
			else if (playerLevel >= 45) {
				return 1;
			}
		}
		return 0;
	}

	/**
	 * Stigma is a worn check available slots
	 *
	 * @param player
	 * @param item
	 * @return
	 */
	private static boolean isPossibleEquippedStigma(Player player, Item item) {
		if (player == null || (item == null || !item.getItemTemplate().isStigma()))
			return false;

		long itemSlotToEquip = item.getEquipmentSlot();

		// Stigma
		if (ItemSlot.isRegularStigma(itemSlotToEquip)) {
			int stigmaCount = getPossibleStigmaCount(player);

			if (stigmaCount > 0) {
				if (stigmaCount == 1) {
					if (itemSlotToEquip == ItemSlot.STIGMA1.getSlotIdMask())
						return true;
				}
				else if (stigmaCount == 2) {
					if (itemSlotToEquip == ItemSlot.STIGMA1.getSlotIdMask() || itemSlotToEquip == ItemSlot.STIGMA2.getSlotIdMask())
						return true;
				}
				else if (stigmaCount == 3) {
					return true;
				}
			}
		}
		// Advenced Stigma
		else if (ItemSlot.isAdvancedStigma(itemSlotToEquip)) {
			int advStigmaCount = getPossibleAdvencedStigmaCount(player);

			if (advStigmaCount > 0) {
				if (advStigmaCount == 1) {
					if (itemSlotToEquip == ItemSlot.ADV_STIGMA1.getSlotIdMask())
						return true;
				}
				else if (advStigmaCount == 2) {
					if (itemSlotToEquip == ItemSlot.ADV_STIGMA1.getSlotIdMask() || itemSlotToEquip == ItemSlot.ADV_STIGMA2.getSlotIdMask())
						return true;
				}
				else if (advStigmaCount == 3) {
					return true;
				}
			}
		}
		return false;
	}

   public static void chargeStigma(Player player, Item stigma, Item chargeStone) {
	  Stigma stigmaInfo = stigma.getItemTemplate().getStigma();
	  
	  if (EnchantsConfig.ENCHANT_STIGMA_DISABLED) {
		  PacketSendUtility.sendMessage(player, "Усиление невозможно");
		  return;
	  }
	  if (stigma.getItemId() != chargeStone.getItemId() || chargeStone.getEnchantLevel() > 0) {
		 return;
	  }

	  if (!stigma.isStigmaChargeable()) {
		 return;
	  }
	  
	  if(stigma.getEnchantLevel() >= EnchantsConfig.MAX_STIGMA_LEVEL) {
		  PacketSendUtility.sendMessage(player, "Max stigma enchant level reached. Can't enchant more.");
		  return;
	  }
	  
	  float success = 100.0f;
	  
	  if(EnchantsConfig.USE_RETAIL_STIGMA_ENCHANT_FORMULA) {
		  if (stigma.getEnchantLevel() < 10)
				 success -= stigma.getEnchantLevel() * 10.0f;
			  else
				 success = 10.0f;
	  }
	  else {
		  success = EnchantsConfig.STIGMA_ENCHANT_CHANCE;
	  }
	  final boolean isSuccess = Rnd.get() * 100 < success;

	  final int parentItemId = stigma.getItemId();
	  final int parntObjectId = stigma.getObjectId();
	  final int parentNameId = stigma.getNameId();
	  PacketSendUtility.broadcastPacket(player,
				new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId, chargeStone.getObjectId(), parentItemId, 5000, 0, 0),
				true);
		final ItemUseObserver observer = new ItemUseObserver() {
			@Override
			public void abort() {
				player.getController().cancelTask(TaskId.ITEM_USE);
				player.removeItemCoolDown(stigma.getItemTemplate().getUseLimits().getDelayId());
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_CANCELED(new DescriptionId(parentNameId)));
				PacketSendUtility.broadcastPacket(player,
						new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId, chargeStone.getObjectId(), parentItemId, 0, 2, 0),
						true);
				player.getObserveController().removeObserver(this);
			}
		};
		player.getObserveController().attach(observer);
		player.getController().addTask(TaskId.ITEM_USE,
			ThreadPoolManager.getInstance().schedule(() -> {
				player.getObserveController().removeObserver(observer);
				PacketSendUtility.broadcastPacket(player,
						new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId, parentItemId, 0, isSuccess ? 1 : 2, 1), true);
				if (!player.getInventory().decreaseByObjectId(chargeStone.getObjectId(), 1, ItemPacketService.ItemUpdateType.DEC_STIGMA_USE))
					return;
				if (!isSuccess) {
					if (stigma.isEquipped())
						player.getEquipment().unEquipItem(stigma.getObjectId(), 0);
					player.getInventory().decreaseByObjectId(stigma.getObjectId(), 1, ItemPacketService.ItemUpdateType.DEC_STIGMA_USE);
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_STIGMA_ENCHANT_FAIL(stigma.getNameId()));
				} else {
					stigma.setEnchantLevel(stigma.getEnchantLevel() + 1);
					if(stigma.isEquipped()) {
						removeStigmaSkills(player, stigmaInfo, stigma.getEnchantLevel() - 1, false);
						addStigmaSkills(player, stigmaInfo, stigma.getEnchantLevel());
					}
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_STIGMA_ENCHANT_SUCCESS(stigma.getNameId()));
					PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, stigma));
					if (stigma.getPersistentState() != PersistentState.DELETED) {
						stigma.setPersistentState(PersistentState.UPDATE_REQUIRED);
						if (stigma.isEquipped())
							player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
						else
							player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);
					}
				}
			}, 5000));
   }
   
   private static void addStigmaSkills(Player player, Stigma stigma, int stigmaLevel) {
	   for (StigmaSkill rs : stigma.getSkills(stigmaLevel)) {
			player.getSkillList().addStigmaSkill(player, getStigmaLearnSkillsById(rs.getSkillId(), rs.getSkillLvl(), player, false), true);
		}
   }
   
   private static void removeStigmaSkills(Player player, Stigma stigma, int stigmaLevel, boolean onUnequip) {
		for (StigmaSkill sSkill : stigma.getSkills(stigmaLevel)) {
			int nameId = DataManager.SKILL_DATA.getSkillTemplate(sSkill.getSkillId()).getNameId();
			if(onUnequip)
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_STIGMA_YOU_CANNOT_USE_THIS_SKILL_AFTER_UNEQUIP_STIGMA_STONE(nameId));
		}
		for (StigmaSkill rs : stigma.getSkills(stigmaLevel)) {
			for (StigmaSkill sSkill : getStigmaLearnSkillsById(rs.getSkillId(), rs.getSkillLvl(), player, true)) {
				SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(sSkill.getSkillId());
				if (template.isToggle()) {
					PacketSendUtility.sendPacket(player, new SM_SKILL_ACTIVATION(rs.getSkillId(), false));
				}
				SkillLearnService.removeSkill(player, sSkill.getSkillId());
				player.getEffectController().removeEffect(sSkill.getSkillId());
			}
		}
		removeLinkedStigmaSkills(player);
   }
}