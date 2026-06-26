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
package org.lightning.digital.game.services.player;

import java.sql.Timestamp;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.HouseObjectCooldownsDAO;
import org.lightning.digital.game.database.dao.ItemCooldownsDAO;
import org.lightning.digital.game.database.dao.PlayerCooldownsDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerEffectsDAO;
import org.lightning.digital.game.database.dao.PlayerLifeStatsDAO;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.world.WorldService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.summons.SummonMode;
import org.lightning.digital.game.model.summons.UnsummonType;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.clientpackets.CM_QUIT;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.BrokerService;
import org.lightning.digital.game.services.ChatService;
import org.lightning.digital.game.services.DuelService;
import org.lightning.digital.game.services.ExchangeService;
import org.lightning.digital.game.services.FatigueService;
import org.lightning.digital.game.services.GameSupportService;
import org.lightning.digital.game.services.KiskService;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.PrisonService;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.services.PunishmentService;
import org.lightning.digital.game.services.RepurchaseService;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.anticheat.AnticheatService;
import org.lightning.digital.game.services.custom.BanditService;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.custom.OnlineBonusService;
import org.lightning.digital.game.services.drop.DropService;
import org.lightning.digital.game.services.findgroup.FindGroupService;
import org.lightning.digital.game.services.summons.SummonsService;
import org.lightning.digital.game.services.toypet.PetSpawnService;
import org.lightning.digital.game.taskmanager.tasks.ExpireTimerTask;
import org.lightning.digital.game.utils.audit.GMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public class PlayerLeaveWorldService {

	private static final Logger log = LoggerFactory.getLogger(PlayerLeaveWorldService.class);

	/**
	 * @param player
	 * @param delay
	 */
	public static final void startLeaveWorldDelay(final Player player, int delay) {
		// force stop movement of player
		player.getController().stopMoving();
		ThreadPoolManager.getInstance().schedule(() -> { startLeaveWorld(player); }, delay);
	}

	/**
	 * This method is called when player leaves the game, which includes just
	 * two cases: either player goes back to char selection screen or it's
	 * leaving the game [closing client].<br> <br> <b><font color='red'>NOTICE:
	 * </font> This method is called only from {@link GameConnection} and
	 * {@link CM_QUIT} and must not be called from anywhere else</b>
	 */
	public static final void startLeaveWorld(Player player) {
		log.info("Player logged out: " + player.getName() + " Account: " + (player.getClientConnection() != null ? player.getClientConnection().getAccount().getName() : "disconnected"));
		
		FindGroupService.getInstance().removeFindGroup(player.getRace(), 0x00, player.getObjectId());
		FindGroupService.getInstance().removeFindGroup(player.getRace(), 0x04, player.getObjectId());
		player.onLoggedOut();
		BrokerService.getInstance().removePlayerCache(player);
		ExchangeService.getInstance().cancelExchange(player);
		RepurchaseService.getInstance().removeRepurchaseItems(player);
		if (AutoGroupConfig.AUTO_GROUP_ENABLE) {
			AutoGroupService.getInstance().onPlayerLogOut(player);
		}
		SerialKillerService.getInstance().onLogout(player);
		WorldActionService.getInstance().onPlayerLogOut(player);
		GMService.getInstance().onPlayerLogedOut(player);
		KiskService.getInstance().onLogout(player);
		player.getMoveController().abortMove();
		
		if (player.isLooting())
			DropService.getInstance().closeDropList(player, player.getLootingNpcOid());

		// Update prison timer
		if (player.isInPrison()) {
			long prisonTimer = System.currentTimeMillis() - player.getStartPrison();
			prisonTimer = player.getPrisonTimer() - prisonTimer;
			player.setPrisonTimer(prisonTimer);
			log.debug("Update prison timer to " + prisonTimer / 1000 + " seconds !");
		}
		// store current effects
		MySQLDataBaseLoader.get(PlayerEffectsDAO.class).storePlayerEffects(player);
		MySQLDataBaseLoader.get(PlayerCooldownsDAO.class).storePlayerCooldowns(player);
		MySQLDataBaseLoader.get(ItemCooldownsDAO.class).storeItemCooldowns(player);
		MySQLDataBaseLoader.get(HouseObjectCooldownsDAO.class).storeHouseObjectCooldowns(player);
		MySQLDataBaseLoader.get(PlayerLifeStatsDAO.class).updatePlayerLifeStat(player);
	
		PlayerGroupService.onPlayerLogout(player);
		PlayerAllianceService.onPlayerLogout(player);
		// fix legion warehouse exploits
		LegionService.getInstance().LegionWhUpdate(player);
		player.getEffectController().removeAllEffects(true);
		player.getLifeStats().cancelAllTasks();

		if (player.getLifeStats().isAlreadyDead()) {
			if (player.isInInstance())
				PlayerReviveService.instanceRevive(player);
			else
				PlayerReviveService.bindRevive(player);
		}
		else if (DuelService.getInstance().isDueling(player.getObjectId())) {
			DuelService.getInstance().loseDuel(player);
		}
		Summon summon = player.getSummon();
		if (summon != null) {
			SummonsService.doMode(SummonMode.RELEASE, summon, UnsummonType.LOGOUT);
		}
		PetSpawnService.dismissPet(player, true);

		if (player.getPostman() != null)
			player.getPostman().getController().onDelete();
		player.setPostman(null);

		PrisonService.getInstance().stopPrisonTask(player, true);
		PunishmentService.stopGatherableTask(player, true);

		if (player.isLegionMember())
			LegionService.getInstance().onLogout(player);
		
		AchievementEngine.getInstance().onLogOut(new AchievementEnv(null, player, 0));

		QuestEngine.getInstance().onLogOut(new QuestEnv(null, player, 0, 0));

		player.getController().delete();
		player.getCommonData().setOnline(false);
		player.getCommonData().setLastOnline(new Timestamp(System.currentTimeMillis()));
		player.setClientConnection(null);

		MySQLDataBaseLoader.get(PlayerDAO.class).onlinePlayer(player, false);

		if (ServersConfig.CHAT_SERVER_ENABLED)
			ChatService.onPlayerLogout(player);

		PlayerService.storePlayer(player);

		ExpireTimerTask.getInstance().removePlayer(player);
		if (player.getCraftingTask() != null)
			player.getCraftingTask().stop(true);
		player.getEquipment().setOwner(null);
		player.getInventory().setOwner(null);
		player.getWarehouse().setOwner(null);
		player.getStorage(StorageType.ACCOUNT_WAREHOUSE.getId()).setOwner(null);
		
		OnlineBonusService.getInstance().onLogout(player);
		HTMLEngine.getInstance().onLogout(player);
		BanditService.getInstance().onLogOut(player);
		LadersService.getInstance().onLogoutPlayer(player);
		PlayerDeletingService.getInstance().onLogOut(player.getPlayerAccount());
		PrivilegesService.getInstance().onPlayerLogOut(player);
		FatigueService.getInstance().onPlayerLogout(player);
		WorldService.onPlayerLogOut(player);
		GameSupportService.getInstance().onLeaveWorld(player);
		AnticheatService.getInstance().onPlayerLogout(player);
	}

	/**
	 * @param player
	 */
	public static void tryLeaveWorld(Player player) {
		player.getMoveController().abortMove();
		if (player.getController().isInShutdownProgress())
			PlayerLeaveWorldService.startLeaveWorld(player);
		// prevent ctrl+alt+del / close window exploit
		else {
			int delay = 15;
			PlayerLeaveWorldService.startLeaveWorldDelay(player, (delay * 1000));
		}
	}

}
