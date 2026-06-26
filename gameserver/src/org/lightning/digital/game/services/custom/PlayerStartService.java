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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerQuestListDAO;
import org.lightning.digital.game.database.dao.PlayerStartDAO;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RewardType;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_CUBE_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.services.ClassChangeService;
import org.lightning.digital.game.services.CubeExpandService;
import org.lightning.digital.game.services.SkillLearnService;
import org.lightning.digital.game.services.custom.customStart.CustomStartService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerStartService {

	private static final Logger log = LoggerFactory.getLogger(PlayerStartService.class);
	private static PlayerStartDAO DAO = MySQLDataBaseLoader.get(PlayerStartDAO.class);
	private static int [] elyQuests = {1000, 1006, 1007, 1929, 30217, 11276, 11049, 3932, 3931, 3930, 1044, 11550, 10040};
	private static int [] asmoQuests = {2000, 2008, 2009, 2900, 30317, 21278, 21049, 4936, 4935, 4934, 2042, 21550, 20040};
	
	public PlayerStartService() {
		log.info("[PlayerStartService]: load service.");
	}

	public void onLogin(Player player) {
		if (!PvpServerConfig.PVP_SERVER_ENABLED) {
			return;
		}
		if (!player.getPlayerClass().isStartingClass()) {
			return;
		}
		if (DAO.select(player) == 1) {
			return;
		}
		
		player.getCommonData().setLevel(9);
		player.getController().upgradePlayer();
		DAO.add(player);
		log.info("[PlayerStartService]: Player: " + player.getName() + " added to the player class changes table.");
	}
	
	public void onUpdate(Player player) {
		if (!PvpServerConfig.PVP_SERVER_ENABLED) {
			return;
		}
		
		if (player.getLevel() >= 9 && !player.getPlayerClass().isStartingClass()) {
			return;
		}
		
		switch(player.getRace()) {
			case ELYOS:
				switch (player.getPlayerClass()) {
					case WARRIOR:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 2375, 1006));
						break;
					case SCOUT:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 2716, 1006));
						break;
					case MAGE:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3057, 1006));
						break;
					case PRIEST:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3398, 1006));
						break;
					case ENGINEER:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3739, 1006));
						break;
					case ARTIST:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 4080, 1006));
						break;
				}
				break;
			case ASMODIANS:
				switch (player.getPlayerClass()) {
					case WARRIOR:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3057, 2008));
						break;
					case SCOUT:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3398, 2008));
						break;
					case MAGE:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3739, 2008));
						break;
					case PRIEST:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 4080, 2008));
						break;
					case ENGINEER:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3569, 2008));
						break;
					case ARTIST:
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 3910, 2008));
						break;
				}
				break;
		}	
	}
	
	private static void setClass(Player player, PlayerClass playerClass) {
		if (DAO.select(player) == 1) {
			log.warn("[PlayerStartService]: Player: " + player.getName() + " has already received his starting set.");
			return;
		}
		
		if (!ClassChangeService.validateSwitch(player, playerClass)) {
			return;
		}
		
		player.getCommonData().setPlayerClass(playerClass);
		
		if(PvpServerConfig.NEW_CHARACTERS_MAX_LEVEL) {
			player.getCommonData().setDaeva(true);
			player.getCommonData().setLevel(GSConfig.PLAYER_MAX_LEVEL);
			player.getCommonData().addExp(584561235, RewardType.QUEST);
		}
			
		if(PvpServerConfig.NEW_CHARACTERS_MAX_STIGMA) {
			player.getCommonData().setAdvancedStigmaSlotSize(11);
			PacketSendUtility.sendPacket(player, SM_CUBE_UPDATE.stigmaSlots(player.getCommonData().getAdvancedStigmaSlotSize()));
		}
		
		if(PvpServerConfig.NEW_CHARACTERS_EXPAND_CUBE)
			expandOnX(player, false, 14);
		
		if(PvpServerConfig.NEW_CHARACTERS_FULL_CRAFTING_SKILLS) {
			player.getSkillList().addSkill(player, 30001, 499);
			player.getSkillList().addSkill(player, 30002, 499);
			player.getSkillList().addSkill(player, 30003, 499);
			player.getSkillList().addSkill(player, 40001, 549);
			player.getSkillList().addSkill(player, 40002, 549);
			player.getSkillList().addSkill(player, 40003, 549);
			player.getSkillList().addSkill(player, 40004, 549);
			player.getSkillList().addSkill(player, 40007, 549);
			player.getSkillList().addSkill(player, 40008, 549);
			player.getSkillList().addSkill(player, 40010, 549);
		}
		
		if(PvpServerConfig.NEW_CHARACTERS_INCREASED_ABYSS_RANK) {
			AbyssPointsService.getInstance().increase(player, 250000);
			player.getAbyssRank().setRank(AbyssRankEnum.STAR1_OFFICER);
			PacketSendUtility.broadcastPacketAndReceive(player, new SM_ABYSS_RANK_UPDATE(0, player));
		}
		
		if(PvpServerConfig.NEW_CHARACTERS_ADD_STARTING_ITEMS) {
			CustomStartService.getInstance().onLoad(player);
		}
		
		SkillLearnService.addMissingSkills(player);
		DAO.update(player);
		MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(player);
		MySQLDataBaseLoader.get(PlayerQuestListDAO.class).store(player);
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(0, 0, 0));
		player.getController().upgradePlayer();
	}

	
	private static void expandOnX(Player player, boolean b, int amount) {
		for(int i = 0; i < amount; i++)
			CubeExpandService.expand(player, 1);
	}

	private static void completeQuest(Player player, int questId) {
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null) {
			qs.setStatus(QuestStatus.COMPLETE);
			qs.setQuestVar(1);
			qs.setCompleteCount(qs.getCompleteCount() + 1);	
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(questId, qs.getStatus(), qs.getQuestVars()
					.getQuestVars(), qs.getFlags()));
		}
		else {
			player.getQuestStateList().addQuest(questId, new QuestState(questId, QuestStatus.COMPLETE, 0, 0, null, 0, null));
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(questId, QuestStatus.COMPLETE.value(), 0, 0));
			player.getController().updateNearbyQuests();
			completeQuest(player, questId);
		}
	}
	
	public void selectPlayerClass(Player player, int dialogId) {
		if (!PvpServerConfig.PVP_SERVER_ENABLED) {
			return;
		}
		if (player.getRace() == Race.ELYOS) {
			switch (dialogId) {
			case 2376:
				setClass(player, PlayerClass.getPlayerClassById((byte) 1));
				break;
			case 2461:
				setClass(player, PlayerClass.getPlayerClassById((byte) 2));
				break;
			case 2717:
				setClass(player, PlayerClass.getPlayerClassById((byte) 4));
				break;
			case 2802:
				setClass(player, PlayerClass.getPlayerClassById((byte) 5));
				break;
			case 3058:
				setClass(player, PlayerClass.getPlayerClassById((byte) 7));
				break;
			case 3143:
				setClass(player, PlayerClass.getPlayerClassById((byte) 8));
				break;
			case 3399:
				setClass(player, PlayerClass.getPlayerClassById((byte) 10));
				break;
			case 3484:
				setClass(player, PlayerClass.getPlayerClassById((byte) 11));
				break;
			case 3825:
				setClass(player, PlayerClass.getPlayerClassById((byte) 13));
				break;
			case 3740:
				setClass(player, PlayerClass.getPlayerClassById((byte) 14));
				break;
			case 4081:
				setClass(player, PlayerClass.getPlayerClassById((byte) 16));
				break;

			}
			for (int quest_id : elyQuests) {
				completeQuest(player, quest_id);
			}
		} else if (player.getRace() == Race.ASMODIANS) {
			switch (dialogId) {
			case 3058:
				setClass(player, PlayerClass.getPlayerClassById((byte) 1));
				break;
			case 3143:
				setClass(player, PlayerClass.getPlayerClassById((byte) 2));
				break;
			case 3399:
				setClass(player, PlayerClass.getPlayerClassById((byte) 4));
				break;
			case 3484:
				setClass(player, PlayerClass.getPlayerClassById((byte) 5));
				break;
			case 3740:
				setClass(player, PlayerClass.getPlayerClassById((byte) 7));
				break;
			case 3825:
				setClass(player, PlayerClass.getPlayerClassById((byte) 8));
				break;
			case 4081:
				setClass(player, PlayerClass.getPlayerClassById((byte) 10));
				break;
			case 4166:
				setClass(player, PlayerClass.getPlayerClassById((byte) 11));
				break;
			case 3591:
				setClass(player, PlayerClass.getPlayerClassById((byte) 13));
				break;
			case 3570:
				setClass(player, PlayerClass.getPlayerClassById((byte) 14));
				break;
			case 3911:
				setClass(player, PlayerClass.getPlayerClassById((byte) 16));
				break;
			}
			for (int quest_id : asmoQuests) {
				completeQuest(player, quest_id);
			}
		}
	}
	
	public static final PlayerStartService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final PlayerStartService instance = new PlayerStartService();
	}
}
