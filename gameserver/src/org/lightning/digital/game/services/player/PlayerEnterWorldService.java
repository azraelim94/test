/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.configs.main.CraftConfig;
import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.PeriodicSaveConfig;
import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.controllers.effect.EffectsContainer;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerPasskeyDAO;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.world.WorldService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.CharacterBanInfo;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.account.CharacterPasskey.ConnectType;
import org.lightning.digital.game.model.gameobjects.HouseObject;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.gameobjects.player.emotion.Emotion;
import org.lightning.digital.game.model.gameobjects.player.motion.Motion;
import org.lightning.digital.game.model.gameobjects.player.title.Title;
import org.lightning.digital.game.model.gameobjects.state.CreatureSeeState;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.model.items.storage.IStorage;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_RANK;
import org.lightning.digital.game.network.aion.serverpackets.SM_AFTER_TIME_CHECK;
import org.lightning.digital.game.network.aion.serverpackets.SM_CHANNEL_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_CHARACTER_SELECT;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_ENTER_WORLD_CHECK;
import org.lightning.digital.game.network.aion.serverpackets.SM_GAME_TIME;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_MACRO_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_SPAWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_STATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PRICES;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUIT_RESPONSE;
import org.lightning.digital.game.network.aion.serverpackets.SM_RECIPE_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_REQUEST_BEGINNER_SERVER;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_TITLE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_UI_SETTINGS;
import org.lightning.digital.game.network.aion.serverpackets.SM_WAREHOUSE_INFO;
import org.lightning.digital.game.services.AtreianPassportService;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.BrokerService;
import org.lightning.digital.game.services.DisputeLandService;
import org.lightning.digital.game.services.EventClientService;
import org.lightning.digital.game.services.FatigueService;
import org.lightning.digital.game.services.GameSupportService;
import org.lightning.digital.game.services.HousingService;
import org.lightning.digital.game.services.KiskService;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.PrisonService;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.services.PunishmentService;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.SkillLearnService;
import org.lightning.digital.game.services.StigmaService;
import org.lightning.digital.game.services.VortexService;
import org.lightning.digital.game.services.WarehouseService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.PunishmentService.PunishmentType;
import org.lightning.digital.game.services.abyss.AbyssSkillService;
import org.lightning.digital.game.services.anticheat.AnticheatService;
import org.lightning.digital.game.services.ban.ChatBanService;
import org.lightning.digital.game.services.craft.CraftSkillUpdateService;
import org.lightning.digital.game.services.craft.RelinquishCraftStatus;
import org.lightning.digital.game.services.custom.BanditService;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.custom.PlayerStartService;
import org.lightning.digital.game.services.custom.SoundMsgService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.legionwars.LegionWarsService;
import org.lightning.digital.game.services.custom.playerSet.PlayerEquipmentSetService;
import org.lightning.digital.game.services.html.HtmlQuestionsService;
import org.lightning.digital.game.services.mail.MailService;
import org.lightning.digital.game.services.teleport.BindPointTeleportService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.services.toypet.PetService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.taskmanager.tasks.ExpireTimerTask;
import org.lightning.digital.game.tasks.PlayerStorageUpdateTask;
import org.lightning.digital.game.tasks.PlayerUpdateTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.utils.audit.GMService;
import org.lightning.digital.game.utils.collections.ListSplitter;
import org.lightning.digital.game.utils.rates.Rates;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public final class PlayerEnterWorldService {

	private static final Logger log = LoggerFactory.getLogger("GAMECONNECTION_LOG");
	private static final Set<Integer> pendingEnterWorld = new HashSet<Integer>();

	/**
	 * @param objectId
	 * @param client
	 */
	public static final void startEnterWorld(final int objectId, final AionConnection client) {
		// check if char is banned
		PlayerAccountData playerAccData = client.getAccount().getPlayerAccountData(objectId);
		if (playerAccData == null) {
			log.warn("playerAccData == null " + objectId);
			return;
		}
		if (playerAccData.getPlayerCommonData() == null) {
			log.warn("playerAccData.getPlayerCommonData() == null " + objectId);
			return;
		}
//		Timestamp lastOnline = playerAccData.getPlayerCommonData().getLastOnline();
//		if (lastOnline != null && client.getAccount().getAccessLevel() < AdminConfig.GM_LEVEL) {
//			if (System.currentTimeMillis() - lastOnline.getTime() < (GSConfig.CHARACTER_REENTRY_TIME * 1000)) {
//				client.sendPacket(new SM_ENTER_WORLD_CHECK((byte) 6)); // 20 sec time
//				return;
//			}
//		}
		CharacterBanInfo cbi = client.getAccount().getPlayerAccountData(objectId).getCharBanInfo();
		if (cbi != null) {
			if (cbi.getEnd() > System.currentTimeMillis() / 1000) {
				client.close(new SM_QUIT_RESPONSE(), false);
				return;
			}
			else {
				MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).unpunishPlayer(objectId, PunishmentType.CHARBAN);
			}
		}
		// passkey check
		if (SecurityConfig.PASSKEY_ENABLE && !client.getAccount().getCharacterPasskey().isPass()) {
			showPasskey(objectId, client);
		}
		else {
			validateAndEnterWorld(objectId, client);
		}
	}

	/**
	 * @param objectId
	 * @param client
	 */
	private static final void showPasskey(final int objectId, final AionConnection client) {
		client.getAccount().getCharacterPasskey().setConnectType(ConnectType.ENTER);
		client.getAccount().getCharacterPasskey().setObjectId(objectId);
		boolean isExistPasskey = MySQLDataBaseLoader.get(PlayerPasskeyDAO.class).existCheckPlayerPasskey(client.getAccount().getId());

		if (!isExistPasskey)
			client.sendPacket(new SM_CHARACTER_SELECT(0));
		else
			client.sendPacket(new SM_CHARACTER_SELECT(1));
	}

	/**
	 * @param objectId
	 * @param client
	 */
	private static final void validateAndEnterWorld(final int objectId, final AionConnection client) {
		synchronized (pendingEnterWorld) {
			if (pendingEnterWorld.contains(objectId)) {
				log.warn("Skipping enter world " + objectId);
				return;
			}
			pendingEnterWorld.add(objectId);
		}
		int delay = 0;
		// double checked enter world
		if (World.getInstance().findPlayer(objectId) != null) {
			delay = 15000;
			log.warn("Postponed enter world " + objectId);
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			try {
				Player player = World.getInstance().findPlayer(objectId);
				if (player != null) {
					AuditLogger.info(player, "Duplicate player in world");
					client.close(new SM_QUIT_RESPONSE(), false);
					return;
				}
				enterWorld(client, objectId);
			}
			catch (Throwable ex) {
				log.error("Error during enter world " + objectId, ex);
			}
			finally {
				synchronized (pendingEnterWorld) {
					pendingEnterWorld.remove(objectId);
				}
			}
		}, delay);
	}

	/**
	 * @param client
	 * @param objectId
	 */
	public static final void enterWorld(AionConnection client, int objectId) {
		Account account = client.getAccount();
		PlayerAccountData playerAccData = client.getAccount().getPlayerAccountData(objectId);

		if (playerAccData == null) {
			// Somebody wanted to login on character that is not at his account
			return;
		}
		
		final Player player = PlayerService.getPlayer(objectId, account);

		if (player != null && client.setActivePlayer(player)) {
			player.setClientConnection(client);

			log.info("[MAC_AUDIT] Player " + player.getName() + ", PlayerID: " + player.getObjectId() + " (account " + account.getName() + ") has entered world with "
					+ client.getMacAddress() + " MAC, and "+client.getHddSerial()+" HDD serial.");
			World.getInstance().storeObject(player);

			if (SecurityConfig.DUALBOXING) {
				World.getInstance().doOnAllPlayers(new Visitor<Player>() {
					@Override
					public void visit(Player visitors) {
						final AionConnection connection = visitors.getClientConnection();
						if (connection != null && connection.getMacAddress() != null && player.getClientConnection().getMacAddress() != null && visitors != player 
						&& (connection.getMacAddress()).equals(player.getClientConnection().getMacAddress())) {
							if (connection.getIP() != null && player.getClientConnection().getIP() != null && (connection.getIP()).equals(player.getClientConnection().getIP())) {
								if (SecurityConfig.KICK_DUALBOXING && !player.isGM() && !visitors.isGM()) {
									//kick player already in game (visitor)
									visitors.getClientConnection().close(new SM_QUIT_RESPONSE(), false);	
									AuditLogger.info(player, "Dual Boxing detected: Player / Account :" + player.getName() + " / " +  player.getClientConnection().getAccount().getName()
									+ " with MAC / IP: "  + player.getClientConnection().getMacAddress() + " / " + player.getClientConnection().getIP()
									+ " has entered in world with same MAC as Player / Account : "  + visitors.getName() + " / " + visitors.getClientConnection().getAccount().getName()
									+ " - Kicked Player / Account :" + visitors.getName() + " / " + visitors.getClientConnection().getAccount().getName());					
								}
								else {
									AuditLogger.info(player, "Dual Boxing detected: Player / Account :" + player.getName() + " / " +  player.getClientConnection().getAccount().getName()
									+ " with MAC / IP: "  + player.getClientConnection().getMacAddress() + " / " + player.getClientConnection().getIP()
									+ " has entered in world with same MAC as Player / Account : "  + visitors.getName() + " / " + visitors.getClientConnection().getAccount().getName());					
								}	
							}
							else {
								AuditLogger.info(player, "Invalid MAC Address : Player / Account :" + player.getName() + " / " +  player.getClientConnection().getAccount().getName()
								+ " with MAC / IP: "  + player.getClientConnection().getMacAddress() + " / " + player.getClientConnection().getIP()
								+ " has entered in world with same MAC (but different IP) as Player / Account : "  + visitors.getName() + " / " + connection.getAccount().getName()
								+ " with MAC / IP: " + connection.getMacAddress() + " / " + connection.getIP());
							}
						}
					}
				});
			}

			StigmaService.onPlayerLogin(player);
			AnticheatService.getInstance().onPlayerLogin(player);

			/**
			 * Energy of Repose must be calculated before sending SM_STATS_INFO
			 */
			if (playerAccData.getPlayerCommonData().getLastOnline() != null) {
				long lastOnline = playerAccData.getPlayerCommonData().getLastOnline().getTime();
				PlayerCommonData pcd = player.getCommonData();
				long secondsOffline = (System.currentTimeMillis() / 1000) - lastOnline / 1000;
				if (pcd.isReadyForSalvationPoints()) {
					// 10 mins offline = 0 salvation points.
					if (secondsOffline > 10 * 60) {
						player.getCommonData().resetSalvationPoints();
					}
				}
				if (pcd.isReadyForReposteEnergy()) {
					pcd.updateMaxReposte();
					// more than 4 hours offline = start counting Reposte Energy addition.
					if (secondsOffline > 4 * 3600) {
						double hours = secondsOffline / 3600d;
						long maxRespose = player.getCommonData().getMaxReposteEnergy();
						if (hours > 24)
							hours = 24;
						// 24 hours offline = 100% Reposte Energy
						long addResposeEnergy = (long) ((hours / 24) * maxRespose);

						// Additional Energy of Repose bonus
						// TODO: use player house zones
						if (player.getHouseOwnerId() / 10000 * 10000 == player.getWorldId()) {
							switch (player.getActiveHouse().getHouseType()) {
								case STUDIO:
									addResposeEnergy *= 1.05f;
									break;
								default:
									addResposeEnergy *= 1.10f;
									break;
							}
						}

						pcd.addReposteEnergy(addResposeEnergy > maxRespose ? maxRespose : addResposeEnergy);
					}
				}
				if (((System.currentTimeMillis() / 1000) - lastOnline) > 300)
					player.getCommonData().setDp(0);
			}
			
            // Macro list
            client.sendPacket(new SM_MACRO_LIST(player));
			
			WorldActionService.getInstance().onPlayerLogin(player);
			
			client.sendPacket(new SM_REQUEST_BEGINNER_SERVER(NetworkConfig.GAMESERVER_ID));
			if (!player.getSkillList().isSkillPresent(302)) {
				player.getSkillList().addSkill(player, 302, 145);
			}
			// check for missing skill/recipes after ascension
			//TODO Remove in future. Temp fix for those player who still have missing skills
			if (player.getCommonData().isDaeva() && (player.getSkillList().getSkillEntry(30001) != null 
				|| !(player.getSkillList().getSkillEntry(40009) != null) || !(player.getSkillList().getSkillEntry(30002) != null))) {
				SkillLearnService.addNewSkills(player);
				CraftSkillUpdateService.getInstance().setMorphRecipe(player);
			}
			// Update player skills!!!
			SkillLearnService.onEnterWorld(player);
			// Update player skills first!!!
			AbyssSkillService.onEnterWorld(player);
			
			//skills packets are sended twice on our emu, commented out this part for now.
			// TODO: check the split size
			client.sendPacket(new SM_SKILL_LIST(player, player.getSkillList().getBasicSkills()));
			for (PlayerSkillEntry stigmaSkill : player.getSkillList().getStigmaSkills())
				client.sendPacket(new SM_SKILL_LIST(player, stigmaSkill));
			
			for (PlayerSkillEntry linkedStigmaSkill :  player.getSkillList().getLinkedStigmaSkills())
					client.sendPacket(new SM_SKILL_LIST(player, linkedStigmaSkill));
			
			if (player.getSkillCoolDowns() != null)
				client.sendPacket(new SM_SKILL_COOLDOWN(player.getSkillCoolDowns(), true));

			if (player.getItemCoolDowns() != null)
				client.sendPacket(new SM_ITEM_COOLDOWN(player.getItemCoolDowns()));
			
			//AchievementEngine
			AchievementService.getInstance().sendAchievementRewards(player);
			AchievementEngine.getInstance().onLogin(player);
			AchievementEngine.getInstance().onLvlUp(new AchievementEnv(null, player, 0));


			QuestEngine qe = QuestEngine.getInstance();
			qe.sendCompletedQuests(player);
			client.sendPacket(new SM_QUEST_LIST(qe.getQuestList(player)));
			client.sendPacket(new SM_TITLE_INFO(player.getCommonData().getTitleId()));
			QuestEngine.getInstance().onLvlUp(new QuestEnv(null, player, 0, 0));
			if (player.getCommonData().getBonusTitleId() != 0) {
				player.getTitleList().setBonusTitle(player.getCommonData().getBonusTitleId());
			}
			client.sendPacket(new SM_MOTION(player.getMotions().getMotions().values()));
			client.sendPacket(new SM_ENTER_WORLD_CHECK());
			client.sendPacket(new SM_AFTER_TIME_CHECK());//it is also send after enter world check

			byte[] uiSettings = player.getPlayerSettings().getUiSettings();
			byte[] shortcuts = player.getPlayerSettings().getShortcuts();
			byte[] houseBuddies = player.getPlayerSettings().getHouseBuddies();

			if (uiSettings != null)
				client.sendPacket(new SM_UI_SETTINGS(uiSettings, 0));

			if (shortcuts != null)
				client.sendPacket(new SM_UI_SETTINGS(shortcuts, 1));

			if (houseBuddies != null)
				client.sendPacket(new SM_UI_SETTINGS(houseBuddies, 2));

			sendItemInfos(client, player);
			playerLoggedIn(player);

			client.sendPacket(new SM_CHANNEL_INFO(player.getPosition()));

			KiskService.getInstance().onLogin(player);
			TeleportService2.sendSetBindPoint(player);

			// Without player spawn initialization can't access to his mapRegion for chk below
			World.getInstance().preSpawn(player);
			player.getController().validateLoginZone();
			VortexService.getInstance().validateLoginZone(player);

			client.sendPacket(new SM_PLAYER_SPAWN(player));

			// SM_WEATHER miss on login (but he 'live' in CM_LEVEL_READY.. need invistigate)
			client.sendPacket(new SM_GAME_TIME());

			SerialKillerService.getInstance().onLogin(player);

			if (player.isLegionMember())
				LegionService.getInstance().onLogin(player);

			client.sendPacket(new SM_TITLE_INFO(player));
			sendWarehouseItemInfos(client, player);
			client.sendPacket(new SM_EMOTION_LIST((byte) 0, player.getEmotions().getEmotions()));

			// SM_INFLUENCE_RATIO, SM_SIEGE_LOCATION_INFO, SM_RIFT_ANNOUNCE (Balaurea), SM_RIFT_ANNOUNCE (Tiamaranta)
			SiegeService.getInstance().onPlayerLogin(player);

			client.sendPacket(new SM_PRICES());

			if (AutoGroupConfig.AUTO_GROUP_ENABLE) {
				AutoGroupService.getInstance().onPlayerLogin(player);
			}

			client.sendPacket(new SM_INSTANCE_INFO(player, false, player.getCurrentTeam()));

			DisputeLandService.getInstance().onLogin(player);
			client.sendPacket(new SM_ABYSS_RANK(player.getAbyssRank()));
			ChatBanService.onLogin(player);
			
			TranslationService.getInstance().onEnterWorld(player);
			SoundMsgService.onEnterWorld(player);
			
			// LOAD EFFECTS
			for (Entry<EffectsContainer, Integer> entry : player.getEffectController().getLoadEffectMap().entrySet()) {
				final EffectsContainer ec = entry.getKey();
				final int time = entry.getValue();
				SkillEngine.getInstance().applyEffectDirectly(ec.getSkillId(), ec.getSkillLvl(), player, player, time, ec.getNoRemoveType());
		
			}
							
			// Intro message
			TranslationService.getInstance().sendBrightYellowMessage(player, "Добро пожаловать на "+GSConfig.SERVER_NAME+"!", "Welcome to "+GSConfig.SERVER_NAME+"!");
			TranslationService.getInstance().sendYellowMessage(player, "Для получения информации о сервере используйте команду .help", "To get info about server use .help command");
			TranslationService.getInstance().sendYellowMessage(player, "Для отправки жалобы на другого игрока используйте команду .report", "To send complain on player use .report command");
			TranslationService.getInstance().sendBrightYellowMessage(player, "Приятной игры!", "Have a fun!");

			PrivilegesService.getInstance().onPlayerLogin(player);
			player.setRates(Rates.getRatesFor(player.isPremium() ? (byte) 1 : (byte) 0));

			if (player.isGM()) {
				if (AdminConfig.INVULNERABLE_GM_CONNECTION || AdminConfig.INVISIBLE_GM_CONNECTION
						|| AdminConfig.ENEMITY_MODE_GM_CONNECTION.equalsIgnoreCase("Neutral")
						|| AdminConfig.ENEMITY_MODE_GM_CONNECTION.equalsIgnoreCase("Enemy") || AdminConfig.VISION_GM_CONNECTION
						|| AdminConfig.WHISPER_GM_CONNECTION) {
					PacketSendUtility.sendMessage(player, "=============================");
					if (AdminConfig.INVULNERABLE_GM_CONNECTION) {
						player.setInvul(true);
						PacketSendUtility.sendMessage(player, ">> Connection in Invulnerable mode <<");
					}
					if (AdminConfig.INVISIBLE_GM_CONNECTION) {
						player.getEffectController().setAbnormal(AbnormalState.HIDE.getId());
						player.setVisualState(CreatureVisualState.HIDE20);
						PacketSendUtility.broadcastPacket(player, new SM_PLAYER_STATE(player), true);
						PacketSendUtility.sendMessage(player, ">> Connection in Invisible mode <<");
					}
					if (AdminConfig.ENEMITY_MODE_GM_CONNECTION.equalsIgnoreCase("Neutral")) {
						player.setAdminNeutral(3);
						player.setAdminEnmity(0);
						PacketSendUtility.sendMessage(player, ">> Connection in Neutral mode <<");
					}
					if (AdminConfig.ENEMITY_MODE_GM_CONNECTION.equalsIgnoreCase("Enemy")) {
						player.setAdminNeutral(0);
						player.setAdminEnmity(3);
						PacketSendUtility.sendMessage(player, ">> Connection in Enemy mode <<");
					}
					if (AdminConfig.VISION_GM_CONNECTION) {
						player.setSeeState(CreatureSeeState.SEARCH10);
						PacketSendUtility.broadcastPacket(player, new SM_PLAYER_STATE(player), true);
						PacketSendUtility.sendMessage(player, ">> Connection in Vision mode <<");
					}
					if (AdminConfig.WHISPER_GM_CONNECTION) {
						player.setUnWispable();
						PacketSendUtility.sendMessage(player, ">> Accepting Whisper : OFF <<");
					}
					PacketSendUtility.sendMessage(player, "=============================");
				}
			}

			// Alliance Packet after SetBindPoint
			PlayerAllianceService.onPlayerLogin(player);

			if (player.isInPrison())
				PrisonService.getInstance().updatePrisonStatus(player);

			if (player.isNotGatherable())
				PunishmentService.updateGatherableStatus(player);

			PlayerGroupService.onPlayerLogin(player);
			PetService.getInstance().onPlayerLogin(player);

			// ----------------------------- Retail sequence -----------------------------
			MailService.getInstance().onPlayerLogin(player);
			AtreianPassportService.getInstance().onLogin(player);
			HousingService.getInstance().onPlayerLogin(player);
			BrokerService.getInstance().onPlayerLogin(player);
			BindPointTeleportService.onLogin(player);
			client.sendPacket(new SM_RECIPE_LIST(player.getRecipeList().getRecipeList()));
			// ----------------------------- Retail sequence -----------------------------
			if (AutoGroupConfig.AUTO_GROUP_ENABLE) {
				AutoGroupService.getInstance().onPlayerLogin(player);
			}
			
			//PvP Start
			PlayerStartService.getInstance().onLogin(player);

			GMService.getInstance().onPlayerLogin(player);
			
			if(player.getAbyssRank().getRank().getId() > AbyssRankEnum.STAR1_OFFICER.getId()) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_GLORY_POINT_LOSE_COMMON);
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_GLORY_POINT_LOSE_PERSONAL(player.getName(), player.getAbyssRank().getRank().getGpLossPerDay()));
			}
				
			/**
			 * Trigger restore services on login.
			 */
			player.getLifeStats().updateCurrentStats();
			player.getObserveController().notifyHPChangeObservers(player.getLifeStats().getCurrentHp());

			player.getNpcFactions().sendDailyQuest();

			for (StorageType st : StorageType.values()) {
				if (st == StorageType.LEGION_WAREHOUSE)
					continue;
				IStorage storage = player.getStorage(st.getId());
				if (storage != null) {
					for (Item item : storage.getItemsWithKinah())
						if (item.getExpireTime() > 0)
							ExpireTimerTask.getInstance().addTask(item, player);
				}
			}

			for (Item item : player.getEquipment().getEquippedItems())
				if (item.getExpireTime() > 0)
					ExpireTimerTask.getInstance().addTask(item, player);

			for (Item item : player.getEquipment().getEquippedItems()) {
				if (item.getItemTemplate().isArmor()) {
					int[] requiredSkills = item.getItemTemplate().getRequiredSkills();
					if (!player.getEquipment().checkAvailableEquipSkills(requiredSkills)){
						player.getEquipment().unEquipItem(item.getItemId(), item.getEquipmentSlot());
					}
				}
			}
				player.getEquipment().checkRankLimitItems(); // Remove items after offline changed rank

			for (Motion motion : player.getMotions().getMotions().values()) {
				if (motion.getExpireTime() != 0) {
					ExpireTimerTask.getInstance().addTask(motion, player);
				}
			}

			for (Emotion emotion : player.getEmotions().getEmotions()) {
				if (emotion.getExpireTime() != 0) {
					ExpireTimerTask.getInstance().addTask(emotion, player);
				}
			}

			for (Title title : player.getTitleList().getTitles()) {
				if (title.getExpireTime() != 0) {
					ExpireTimerTask.getInstance().addTask(title, player);
				}
			}

			if (player.getHouseRegistry() != null) {
				for (HouseObject<?> obj : player.getHouseRegistry().getObjects()) {
					if (obj.getPersistentState() == PersistentState.DELETED)
						continue;
					if (obj.getObjectTemplate().getUseDays() > 0)
						ExpireTimerTask.getInstance().addTask(obj, player);
				}
			}
			// scheduler periodic update
			player.getController().addTask(
					TaskId.PLAYER_UPDATE,
					ThreadPoolManager.getInstance().scheduleAtFixedRate(new PlayerUpdateTask(player.getObjectId()),
					PeriodicSaveConfig.PLAYER_GENERAL * 1000, PeriodicSaveConfig.PLAYER_GENERAL * 1000));
			player.getController().addTask(
					TaskId.INVENTORY_UPDATE,
					ThreadPoolManager.getInstance().scheduleAtFixedRate(new PlayerStorageUpdateTask(player.getObjectId()),
					PeriodicSaveConfig.PLAYER_ITEMS * 1000, PeriodicSaveConfig.PLAYER_ITEMS * 1000));

			if (EventsConfig.ENABLE_EVENT_SERVICE)
				EventClientService.getInstance().onPlayerLogin(player);

			if (CraftConfig.DELETE_EXCESS_CRAFT_ENABLE)
				RelinquishCraftStatus.removeExcessCraftStatus(player, false);
			
			LegionWarsService.getInstance().onLogin(player);
			BanditService.getInstance().onLogin(player);
			LadersService.getInstance().onLoginPlayer(player);
			PrivilegesService.getInstance().onPlayerLogin(player);
			PlayerEquipmentSetService.getInstance().onLogin(player);
			FatigueService.getInstance().onPlayerLogin(player);
			WorldService.onEnterInstance(player);
			GameSupportService.getInstance().onEnterWorld(player);
			PlayerReturningService.getInstance().onEnterWorld(player);
			HtmlQuestionsService.getInstance().onLogin(player);
		}
		else {
			log.info("[DEBUG] enter world" + objectId + ", Player: " + player);
		}
	}

	/**
	 * @param client
	 * @param player
	 */
	// TODO! this method code is really odd [Nemesiss]
	private static void sendItemInfos(AionConnection client, Player player) {
		// Cubesize limit set in inventory.
	    int questExpands = player.getQuestExpands();
		int npcExpands = player.getNpcExpands();
		int itemExpands = player.getItemExpands();
		player.setCubeLimit();
		player.setWarehouseLimit();
		// items
		Storage inventory = player.getInventory();
		List<Item> allItems = new ArrayList<Item>();
		if (inventory.getKinah() == 0) {
			inventory.increaseKinah(0); // create an empty object with value 0
		}
		allItems.add(inventory.getKinahItem()); // always included even with 0 count, and first in the packet !
		allItems.addAll(player.getEquipment().getEquippedItems());
		allItems.addAll(inventory.getItems());

		ListSplitter<Item> splitter = new ListSplitter<>(allItems, 10, true);
		while (splitter.hasMore()) {
			client.sendPacket(new SM_INVENTORY_INFO(splitter.isFirst(), splitter.getNext(), npcExpands, questExpands, itemExpands, player));
		}

		client.sendPacket(new SM_INVENTORY_INFO(false, new ArrayList<Item>(0), npcExpands, questExpands, itemExpands, player));
		client.sendPacket(new SM_STATS_INFO(player));
	}

	private static void sendWarehouseItemInfos(AionConnection client, Player player) {
		WarehouseService.sendWarehouseInfo(player, true);
		// from 30 to 49, from 60 to 79 
		for (int i = StorageType.PET_BAG_MIN - 2; i <= StorageType.HOUSE_WH_MAX; i++) {
			if (i >= 50 && i < StorageType.HOUSE_WH_MIN)
				continue;
			IStorage storage = player.getStorage(i);
			if (storage == null || storage.getItemsWithKinah().size() == 0) {
				client.sendPacket(new SM_WAREHOUSE_INFO(null, i, 0, true, player));
				continue;
			}
			ListSplitter<Item> splitter = new ListSplitter<>(storage.getItemsWithKinah(), 10, true);
			while (splitter.hasMore()) {
				client.sendPacket(new SM_WAREHOUSE_INFO(splitter.getNext(), i, 0, splitter.isFirst(), player));
			}
			client.sendPacket(new SM_WAREHOUSE_INFO(null, i, 0, false, player));
		}
	}
	/**
	 * @param player
	 */
	private static void playerLoggedIn(Player player) {
		log.info("Player logged in: " + player.getName() + " Account: " + player.getClientConnection().getAccount().getName());
		MySQLDataBaseLoader.get(PlayerDAO.class).onlinePlayer(player, true);
		player.onLoggedIn();
	}

//	private static void showPremiumAccountInfo(AionConnection client, Account account) {
//		byte membership = account.getMembership();
//		if (membership > 0) {
//			String accountType = "";
//			switch (account.getMembership()) {
//				case 1:
//					accountType = "premium";
//					break;
//				case 2:
//					accountType = "VIP";
//					break;
//			}
//			client.sendPacket(new SM_MESSAGE(0, null, "Your account is " + accountType, ChatType.GOLDEN_YELLOW));
//		}
//	}
}
