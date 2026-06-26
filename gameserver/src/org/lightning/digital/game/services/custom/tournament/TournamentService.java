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
package org.lightning.digital.game.services.custom.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author Alexey
 *
 */
public class TournamentService {

	private static final Logger log = LoggerFactory.getLogger("TOURNAMENT");
	private static final TournamentService instance = new TournamentService();
	
	private static final int eventId = 6000001;
	
	private Map<Integer, TournamentSolo> tournaments = new ConcurrentHashMap<Integer,TournamentSolo>();
	
	/**
	 * Registers tournament lobby in the service
	 * @param lobby
	 */
	public TournamentSolo onStart(WorldMapInstance lobby, Point entryPoint) {
		log.info("New tournament lobby created. InstanceID: "+lobby.getInstanceId());
		TournamentSolo ts = new TournamentSolo(lobby, entryPoint);
		this.tournaments.put(ts.getId(), ts);
		return ts;
	}
	
	public void onEnd(WorldMapInstance lobby) {
		log.info("Tournament "+lobby.getInstanceId()+" finished");
		this.tournaments.remove(lobby.getInstanceId());
	}
	
	/**
	 * Registers player for specified lobby
	 * @param player
	 * @param lobby
	 */
	public void registerPlayer(Player player, WorldMapInstance lobby) {
		TournamentSolo ts = tournaments.get(lobby.getInstanceId());
		if(ts != null && !ts.isRegistered(player.getObjectId())) {
			log.info(player.getName()+" registered in tournament with id: "+lobby.getInstanceId());
			ts.register(player.getObjectId());
		}
	}
	
	public boolean onWin(Player player) {
		TournamentSolo ts = getTournamentByPlayer(player.getObjectId());
		if(ts != null) {
			log.info(player.getName()+" won tournament battle. TournamentID: "+ts.getId());
			WorldMapInstance instance = ts.getLobby();
			Point entryPoint = ts.getEntryPoint();
			String nextStage = ts.getTournamentPlace();
			TranslationService.getInstance().sendMessage(player, "Вы проходите в следующий этап турнира: "+nextStage, "You go to the next stage of the tournament: "+nextStage);
			TeleportService2.teleportTo(player, instance.getMapId(), instance.getInstanceId(), entryPoint.getX(), entryPoint.getY(), entryPoint.getZ(), entryPoint.getH());
			ts.moveToNextRound(player.getObjectId());
			if(ts.totalPlayersSize() == 2) {
				rewardWinner(player);
			}
			return true;
		}
		return false;
	}
	
	public boolean onTechiqueWin(Player player) {
		TournamentSolo ts = getTournamentByPlayer(player.getObjectId());
		if(ts != null) {
			log.info(player.getName()+" technique won tournament battle. TournamentID: "+ts.getId());
			WorldMapInstance instance = ts.getLobby();
			Point entryPoint = ts.getEntryPoint();
			String nextStage = ts.getTournamentPlace();
			TranslationService.getInstance().sendMessage(player, "Ваш противник вышел из игры, вы проходите в следующий этап турнира: "+nextStage, "You go to the next stage of the tournament: "+nextStage);
			TeleportService2.teleportTo(player, instance.getMapId(), instance.getInstanceId(), entryPoint.getX(), entryPoint.getY(), entryPoint.getZ(), entryPoint.getH());
			ts.moveToNextRound(player.getObjectId());
			if(ts.totalPlayersSize() == 2) {
				rewardWinner(player);
			}
			return true;
		}
		return false;
	}
	
	public boolean onDefeat(Player player) {
		TournamentSolo ts = getTournamentByPlayer(player.getObjectId());
		if(ts != null) {
			ts.unregister(player.getObjectId());
			log.info(player.getName()+" loose tournament battle. TournamentID: "+ts.getId());
			TranslationService.getInstance().sendMessage(player, "Вы потерпели поражение в битве, и выбываете из турнира", "You loose the battle and drop out of the tournament");

			if(ts.totalPlayersSize() == 2) {
				AchievementEngine.getInstance().onCustomAchievNotify(new AchievementEnv(player, player, 6000), 6000);
				announce(player.getName()+" занимает третье место на турнире 1х1!", player.getName()+" got third place on 1x1 Tournament!", 100);
			}
			else if(ts.totalPlayersSize() == 1) {
				AchievementEngine.getInstance().onCustomAchievNotify(new AchievementEnv(player, player, 6001), 6001);
				announce(player.getName()+" занимает второе место на турнире 1х1!", player.getName()+" got second place on 1x1 Tournament!", 100);
			}
			TeleportService2.teleportFromEvent(player);
			return true;
		}
		return false;
	}
	
	public boolean onLeave(Integer playerId) {
		TournamentSolo ts = getTournamentByPlayer(playerId);
		if(ts != null) {
			log.info(playerId+" leaved tournament. TournamentID: "+ts.getId());
			ts.unregister(playerId);
			return true;
		}
		return false;
	}
	
	public void startBattle_1x1(TournamentSolo ts) {
		log.info("Attempt to start tournament round. TournamentID: "+ts.getId());
		List<Player> players = ts.getLobby().getPlayersInside();
//		Collections.sort(players, new Comparator<Player>() {
//			@Override
//			public int compare(Player o1, Player o2) {
//				return o1.getLadderRank().getPoints() - o2.getLadderRank().getPoints();
//			}
//		});
		CustomEvent event = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(eventId);
		for(int i = 0; i < players.size(); i+=2) {
			try {
				Player p1 = players.get(i);
				int nextPlayerIndex = i+1;
				if(nextPlayerIndex > players.size() - 1) {
					onTechiqueWin(p1);
					break;
				}
				Player p2 = players.get(i+1);
				List<Player> participants = new ArrayList<Player>(2);
				participants.add(p1);
				participants.add(p2);
				teleportPlayers(participants, event);
				participants.clear();
			}
			catch(Exception e) {
				log.error("Error while starting tournament", e);
			}
		}
	}
	
	public void rewardWinner(final Player player) {
		log.info("Reward "+player.getName()+" for win in 1x1 Tournament!");
		AchievementEngine.getInstance().onCustomAchievNotify(new AchievementEnv(player, player, 6002), 6002);
		announce(player.getName()+" становится победителем турнира 1х1!", player.getName()+" becomes 1x1 Tournament winner!", 1500);
	}
	
	private void announce(final String messageRu, final String messageEn, long delay) {
		ThreadPoolManager.getInstance().schedule(() -> {
			World.getInstance().doOnAllPlayers((Player) -> {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(Player, "Tournament 1x1", messageRu, messageEn);
			});
		}, delay);
	}
	

	
	private TournamentSolo getTournamentByPlayer(Integer pid) {
		for(TournamentSolo ts : this.tournaments.values())
			if(ts.isRegistered(pid))
				return ts;
		return null;
	}
	
	private void teleportPlayers(List<Player> participants, CustomEvent event) {
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
			if(instance == null) {
				WorldMapInstance newInstance = EventService.getInstance().getNextAvailableEventInstance(event);
				event.setEventInstance(newInstance);
			}
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}

		
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int pointsCounter = 0;
		
		for(Player player : participants) {
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}

			if(event.getRegProperties().isSpawnPersonalRegistrator()) {
				BgService.getInstance().closeWaitWindow(player);
				BgService.getInstance().closeRegIcon(player);
			}
			InstanceService.registerPlayerWithInstance(instance, player);
			TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
		}
	}
	
	public static final TournamentService getInstance() {
		return instance;
	}
}
