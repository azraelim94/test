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
package org.lightning.digital.game;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import org.lightning.digital.game.configs.Config;
import org.lightning.digital.game.configs.main.AIConfig;
import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.configs.main.SiegeConfig;
import org.lightning.digital.game.configs.main.ThreadConfig;
import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.ai.AI2Engine;
import org.lightning.digital.game.engines.commands.admin.AdminCommandEngine;
import org.lightning.digital.game.engines.commands.player.PlayerCommandEngine;
import org.lightning.digital.game.engines.events.EventEngine;
import org.lightning.digital.game.engines.events.services.AccountEventCooldownService;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.services.EventCooldownListService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.instance.InstanceEngine;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.engines.itemAction.ItemActionEngine;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.spawn.CronSpawnsEngine;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.TemporarySpawnEngine;
import org.lightning.digital.game.engines.world.WorldEngine;
import org.lightning.digital.game.engines.zone.ZoneEngine;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.house.MaintenanceTask;
import org.lightning.digital.game.model.siege.Influence;
import org.lightning.digital.game.network.aion.GameConnectionFactoryImpl;
import org.lightning.digital.game.network.chatserver.ChatServer;
import org.lightning.digital.game.network.logger.LoggerServer;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.services.AdminService;
import org.lightning.digital.game.services.AnnouncementService;
import org.lightning.digital.game.services.AtreianPassportService;
import org.lightning.digital.game.services.BaseService;
import org.lightning.digital.game.services.BrokerService;
import org.lightning.digital.game.services.ChallengeTaskService;
import org.lightning.digital.game.services.CuringZoneService;
import org.lightning.digital.game.services.DebugService;
import org.lightning.digital.game.services.DisputeLandService;
import org.lightning.digital.game.services.EventClientService;
import org.lightning.digital.game.services.ExchangeService;
import org.lightning.digital.game.services.FatigueService;
import org.lightning.digital.game.services.FlyRingService;
import org.lightning.digital.game.services.GameSupportService;
import org.lightning.digital.game.services.GameTimeService;
import org.lightning.digital.game.services.HousingBidService;
import org.lightning.digital.game.services.InvasionRaidService;
import org.lightning.digital.game.services.ItemBoostPacketService;
import org.lightning.digital.game.services.LimitedItemTradeService;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.PeriodicSaveService;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.services.RestartService;
import org.lightning.digital.game.services.RiftService;
import org.lightning.digital.game.services.RoadService;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.ShieldService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.TownService;
import org.lightning.digital.game.services.VortexService;
import org.lightning.digital.game.services.WeatherService;
import org.lightning.digital.game.services.abyss.AbyssRankUpdateService;
import org.lightning.digital.game.services.anticheat.AnticheatService;
import org.lightning.digital.game.services.ban.AccountBanService;
import org.lightning.digital.game.services.ban.HDDBanService;
import org.lightning.digital.game.services.ban.IpBanService;
import org.lightning.digital.game.services.ban.MACBanService;
import org.lightning.digital.game.services.custom.BanditService;
import org.lightning.digital.game.services.custom.CustomSpawnsService;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.custom.MatchMakingService;
import org.lightning.digital.game.services.custom.NpcLanguageNameService;
import org.lightning.digital.game.services.custom.OnlineBonusService;
import org.lightning.digital.game.services.custom.OpenWorldService;
import org.lightning.digital.game.services.custom.PlayerStartService;
import org.lightning.digital.game.services.custom.customStart.CustomStartService;
import org.lightning.digital.game.services.custom.customStorage.PlayerStorageService;
import org.lightning.digital.game.services.custom.legionwars.LegionWarsService;
import org.lightning.digital.game.services.custom.playerSet.PlayerEquipmentSetService;
import org.lightning.digital.game.services.drop.DropRegistrationService;
import org.lightning.digital.game.services.html.HtmlQuestionsService;
import org.lightning.digital.game.services.instance.periodic.PeriodicInstanceManager;
import org.lightning.digital.game.services.player.PlayerDeletingService;
import org.lightning.digital.game.services.player.PlayerEventService;
import org.lightning.digital.game.services.player.PlayerLimitService;
import org.lightning.digital.game.services.player.PlayerReturningService;
import org.lightning.digital.game.services.player.PlayerService;
import org.lightning.digital.game.services.player.tasks.PlayerTasksService;
import org.lightning.digital.game.services.reward.RewardService;
import org.lightning.digital.game.services.webshop.WebshopService;
import org.lightning.digital.game.utils.ThreadUncaughtExceptionHandler;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.utils.cron.ThreadPoolManagerRunnableRunner;
import org.lightning.digital.game.utils.gametime.DateTimeUtil;
import org.lightning.digital.game.utils.gametime.GameTimeManager;
import org.lightning.digital.game.utils.idfactory.IDFactory;
import org.lightning.digital.game.world.World;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;
import com.aionemu.commons.network.NioServer;
import com.aionemu.commons.network.ServerCfg;
import com.aionemu.commons.news.GameEngine;
import com.aionemu.commons.news.SavingLogs;
import com.aionemu.commons.services.CronService;
import com.aionemu.commons.utils.AEInfos;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;

/**
 * 
 * @author WeRn
 */
public class GameServer {

	private static int ELYOS_COUNT = 0;
	private static int ASMOS_COUNT = 0;
	private static double ELYOS_RATIO = 0.0;
	private static double ASMOS_RATIO = 0.0;
	private static final ReentrantLock lock = new ReentrantLock();
	
	public static void main(String[] args) throws InterruptedException {
		SavingLogs.initalizeLoggger();
		initalizeLoggger();
		Thread.setDefaultUncaughtExceptionHandler(new ThreadUncaughtExceptionHandler());
		startServer(System.currentTimeMillis());
	}

    private static void initalizeLoggger() {
        LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
        
        try {
            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(lc);
            lc.reset();
            configurator.doConfigure("config/slf4j-logback.xml");
        } 
        catch (JoranException je) {
            throw new RuntimeException("Failed to configure loggers, shutting down...", je);
        }
    }
    
	private static void startServer(long startTime) throws InterruptedException {
		Util.printSection("Logger");
		LoggerManager.load();
		
		final GameEngine[] parallelEngines = new GameEngine[]{
				WorldEngine.getInstance(),
				AI2Engine.getInstance(),
				AchievementEngine.getInstance(),
				InstanceEngine.getInstance(),
				EventEngine.getInstance(),
				QuestEngine.getInstance(),
				HTMLEngine.getInstance(),
				ItemActionEngine.getInstance(),
				PlayerCommandEngine.getInstance(),
				AdminCommandEngine.getInstance()
	    };
		
		TimeUnit.SECONDS.sleep(5);
		
		final CountDownLatch progressLatch = new CountDownLatch(parallelEngines.length);
		
		CronService.initSingleton(ThreadPoolManagerRunnableRunner.class);
		
		Util.printSection("Config");
		Config.load();
		DateTimeUtil.init();
		
		Util.printSection("DataBase");
		MySQLDatabaseFactory.init();
		MySQLDataBaseLoader.getInstance();
		
		Util.printSection("ThreadPool");
		ThreadConfig.load();
		ThreadPoolManager.getInstance();
		
		DataManager.getInstance();
		Util.printSection("IDFactory");
		IDFactory.getInstance();
		
		Util.printSection("Zone");
		ZoneEngine.getInstance().load(null);
		
		TimeUnit.SECONDS.sleep(5);
		
		
		Util.printSection("Engines");
        for (int i = 0; i < parallelEngines.length; i++) {
            final int index = i;
            ThreadPoolManager.getInstance().execute(() -> parallelEngines[index].load(progressLatch));
        }

        try {
            progressLatch.await();
        } 
        catch (InterruptedException e1) {
            LoggerManager.error(e1.toString(), LoggerType.CONSOLE);
        }
        
        TimeUnit.SECONDS.sleep(5);
		
		Util.printSection("Geodata");
		GeoEngine.getInstance().initializeGeo();
		// ZoneService.getInstance().saveMaterialZones();
		System.gc();
		
		Util.printSection("World");
		World.getInstance();
		
		Util.printSection("Drops");
		DropRegistrationService.getInstance();
		
		TimeUnit.SECONDS.sleep(5);
		
		GameServer gs = new GameServer();

		AccountBanService.getInstance();
		MACBanService.getInstance();
		HDDBanService.getInstance();
		IpBanService.getInstance();
		
        TimeUnit.SECONDS.sleep(5);
		
		Util.printSection("Players");
		PlayerService.getInstance();
		PlayerDeletingService.getInstance();
		PlayerTasksService.getInstance();
		PlayerReturningService.getInstance();
		
		TimeUnit.SECONDS.sleep(5);

		Util.printSection("Location Data");
		BaseService.getInstance().initBaseLocations();
		SiegeService.getInstance().initSiegeLocations();
		InvasionRaidService.getInstance().initRaidLocations();
		//DAOManager.getDAO(SiegeMercenariesDAO.class).loadActiveMercenaries();
		VortexService.getInstance().initVortexLocations();
		RiftService.getInstance().initRiftLocations();
		
		TimeUnit.SECONDS.sleep(5);
		
		Util.printSection("Spawns");
		SpawnEngine.spawnAll();
		RiftService.getInstance().initRifts();
		TemporarySpawnEngine.spawnAll();
		CronSpawnsEngine.spawnAll();
		if (SiegeConfig.SIEGE_ENABLED)
			ShieldService.getInstance().spawnAll();
		
		TimeUnit.SECONDS.sleep(5);
		
		Util.printSection("Limits");
		LimitedItemTradeService.getInstance().start();
		if (CustomConfig.LIMITS_ENABLED)
			PlayerLimitService.getInstance().scheduleUpdate();
		GameTimeManager.startClock();

		// Init Sieges... It's separated due to spawn engine.
		// It should not spawn siege NPCs
		Util.printSection("Siege Schedule initialization");
		SiegeService.getInstance().initSieges();

		Util.printSection("World Bases initialization");
		BaseService.getInstance().initBases();
		
		Util.printSection("Invasion Raid initialization");
		InvasionRaidService.getInstance().initRaids();

		Util.printSection("Serial Killers initialization");
		SerialKillerService.getInstance().initSerialKillers();

		Util.printSection("Dispute Lands initialization");
		DisputeLandService.getInstance().init();

		Util.printSection("TaskManagers");
		//PacketBroadcaster.getInstance();
		
		GameTimeService.getInstance();
		AnnouncementService.getInstance();
		DebugService.getInstance();
		WeatherService.getInstance();
		BrokerService.getInstance();
		Influence.getInstance();
		ExchangeService.getInstance();
		PeriodicSaveService.getInstance();
		AtreianPassportService.getInstance();
		
		if (AIConfig.SHOUTS_ENABLE)
			NpcShoutsService.getInstance();
		InstanceService.load();

		FlyRingService.getInstance();
		if (!GeoDataConfig.GEO_MATERIALS_ENABLE)
			CuringZoneService.getInstance();
		RoadService.getInstance();
		
		Util.printSection("Points");
		
		AbyssRankUpdateService.getInstance();
		
		
		PeriodicInstanceManager.getInstance();
		if (CustomConfig.ENABLE_REWARD_SERVICE)
			RewardService.getInstance();
		if (EventsConfig.EVENT_ENABLED)
			PlayerEventService.getInstance();
		if (EventsConfig.ENABLE_EVENT_SERVICE)
			EventClientService.getInstance().start();
		
		TimeUnit.SECONDS.sleep(5);
		
		AdminService.getInstance();
		HousingBidService.getInstance().start();
		MaintenanceTask.getInstance();
		TownService.getInstance();
		ChallengeTaskService.getInstance();
		WebshopService.getInstance();
		LegionWarsService.getInstance();
		CustomSpawnsService.getInstance();
		OnlineBonusService.getInstance();
		EventService.getInstance();
		CustomEventsService.getInstance();
		MatchMakingService.getInstance();
		BattlegroundRewardsService.getInstance();
		
		TimeUnit.SECONDS.sleep(5);
		
		PlayerStartService.getInstance();
		PlayerStorageService.getInstance();
		ItemBoostPacketService.getInstance();
		BanditService.getInstance();
		LadersService.getInstance();
		CustomStartService .getInstance();
		PlayerEquipmentSetService.getInstance();
		PrivilegesService.getInstance();
		NpcLanguageNameService.getInstance();
		FatigueService.getInstance();
		EventCooldownListService.getInstance();
		AccountEventCooldownService.getInstance();
		OpenWorldService.getInstance();
		GameSupportService.getInstance();
		HtmlQuestionsService.getInstance();
		AnticheatService.getInstance();
		
		TimeUnit.SECONDS.sleep(5);
		
		Util.printSection("System");
		RestartService.getInstance();
		System.gc();
		AEInfos.printAllInfos();

		Util.printSection("GameServerLog");
		LoggerManager.info("Lightning-Digital Game Server started in " + (System.currentTimeMillis() - startTime) / 1000 + " seconds.", LoggerType.CONSOLE);

		gs.startServers();

		Runtime.getRuntime().addShutdownHook(ShutdownHook.getInstance());

		if (GSConfig.ENABLE_RATIO_LIMITATION) {
			addStartupHook(new StartupHook() {

				@Override
				public void onStartup() {
					lock.lock();
					try {
						ASMOS_COUNT = MySQLDataBaseLoader.get(PlayerDAO.class).getCharacterCountForRace(Race.ASMODIANS);
						ELYOS_COUNT = MySQLDataBaseLoader.get(PlayerDAO.class).getCharacterCountForRace(Race.ELYOS);
						computeRatios();
					}
					catch (Exception e) {
					}
					finally {
						lock.unlock();
					}
					displayRatios(false);
				}
			});
		}

		onStartup();
	}

	/**
	 * Starts servers for connection with aion client and login\chat server.
	 */
	private void startServers() {
		Util.printSection("Starting Network");
		ServerCfg cfg = new ServerCfg(NetworkConfig.GAME_BIND_ADDRESS, NetworkConfig.GAME_PORT, "Game Connections", new GameConnectionFactoryImpl());
		NioServer nioServer = new NioServer(NetworkConfig.NIO_READ_WRITE_THREADS, cfg);

		LoginServer loginServer = LoginServer.getInstance();
		LoggerServer loggerServer = LoggerServer.getInstance();
		ChatServer chatServer = ChatServer.getInstance();
		
		loginServer.setNioServer(nioServer);
		loggerServer.setNioServer(nioServer);
		chatServer.setNioServer(nioServer);

		// Nio must go first
		nioServer.connect();
		loginServer.connect();
		
		if (ServersConfig.LOGGER_SERVER_ENABLED)
			loggerServer.connect();
		if (ServersConfig.CHAT_SERVER_ENABLED)
			chatServer.connect();
	}


	private static Set<StartupHook> startUpHooks = new HashSet<StartupHook>();

	public synchronized static void addStartupHook(StartupHook hook) {
		if (startUpHooks != null)
			startUpHooks.add(hook);
		else
			hook.onStartup();
	}

	private synchronized static void onStartup() {
		final Set<StartupHook> startupHooks = startUpHooks;

		startUpHooks = null;

		for (StartupHook hook : startupHooks)
			hook.onStartup();
	}

	public interface StartupHook {

		public void onStartup();
	}

	/**
	 * @param race
	 * @param i
	 */
	public static void updateRatio(Race race, int i) {
		lock.lock();
		try {
			switch (race) {
				case ASMODIANS:
					GameServer.ASMOS_COUNT += i;
					break;
				case ELYOS:
					GameServer.ELYOS_COUNT += i;
					break;
				default:
					break;
			}

			computeRatios();
		}
		catch (Exception e) {
		}
		finally {
			lock.unlock();
		}

		displayRatios(true);
	}

	private static void computeRatios() {
		if ((GameServer.ASMOS_COUNT <= GSConfig.RATIO_MIN_CHARACTERS_COUNT) && (GameServer.ELYOS_COUNT <= GSConfig.RATIO_MIN_CHARACTERS_COUNT)) {
			GameServer.ASMOS_RATIO = GameServer.ELYOS_RATIO = 50.0;
		}
		else {
			GameServer.ASMOS_RATIO = GameServer.ASMOS_COUNT * 100.0 / (GameServer.ASMOS_COUNT + GameServer.ELYOS_COUNT);
			GameServer.ELYOS_RATIO = GameServer.ELYOS_COUNT * 100.0 / (GameServer.ASMOS_COUNT + GameServer.ELYOS_COUNT);
		}
	}

	private static void displayRatios(boolean updated) {
		LoggerManager.info("FACTIONS RATIO " + (updated ? "UPDATED " : "") + ": E " + String.format("%.1f", GameServer.ELYOS_RATIO) + " % / A "
			+ String.format("%.1f", GameServer.ASMOS_RATIO) + " %", LoggerType.CONSOLE);
	}

	public static double getRatiosFor(Race race) {
		switch (race) {
			case ASMODIANS:
				return GameServer.ASMOS_RATIO;
			case ELYOS:
				return GameServer.ELYOS_RATIO;
			default:
				return 0.0;
		}
	}

	public static int getCountFor(Race race) {
		switch (race) {
			case ASMODIANS:
				return GameServer.ASMOS_COUNT;
			case ELYOS:
				return GameServer.ELYOS_COUNT;
			default:
				return 0;
		}
	}

}
