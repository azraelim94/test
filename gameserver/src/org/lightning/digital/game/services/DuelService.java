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
package org.lightning.digital.game.services;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DuelResult;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.model.summons.SummonMode;
import org.lightning.digital.game.model.summons.UnsummonType;
import org.lightning.digital.game.network.aion.serverpackets.SM_DUEL;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.summons.SummonsService;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.models.InstanceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 */
//TODO переписать сообщения, все красиво
public class DuelService {

	private static Logger log = LoggerFactory.getLogger(DuelService.class);
	private ConcurrentHashMap<Integer, Integer> duels;
	private ConcurrentHashMap<Integer, Future<?>> drawTasks;

	public static final DuelService getInstance() {
		return SingletonHolder.instance;
	}

	private DuelService() {
		this.duels = new ConcurrentHashMap<Integer, Integer>();
		this.drawTasks = new ConcurrentHashMap<Integer, Future<?>>();
		log.info("[DuelService]: started.");
	}

	public void onDuelRequest(Player owner, Player target) {
		/**
		 * Check if requester isn't already in a duel and responder is same race
		 */
		if (isDueling(owner.getObjectId()) || isDueling(target.getObjectId())) {
			PacketSendUtility.sendPacket(owner, SM_SYSTEM_MESSAGE.STR_DUEL_HE_REJECT_DUEL(target.getName()));
			return;
		}
		
		/*
		 * check whether the player and neutral event location
		 */
		if (InstanceType.isInPeace(owner) || InstanceType.isInPeace(target)) {
			sendDuelRequestOwner(owner, target);
		}
		for (ZoneInstance zone : target.getPosition().getMapRegion().getZones((Creature) target)) {
			if (!zone.isOtherRaceDuelsAllowed() && !target.getRace().equals(owner.getRace()) || (!zone.isSameRaceDuelsAllowed() && target.getRace().equals(owner.getRace())) && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
				PacketSendUtility.sendPacket(owner, SM_SYSTEM_MESSAGE.STR_MSG_DUEL_CANT_IN_THIS_ZONE);
				return;
			}
		}
        sendDuelRequestOwner(owner, target);
	}

	private void sendDuelRequestOwner(Player owner, Player target) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(owner) {

			@Override
			public void acceptRequest(Creature requester, Player responder) {
				PacketSendUtility.sendPacket(owner, SM_SYSTEM_MESSAGE.STR_DUEL_WITHDRAW_REQUEST(target.getName()));
			}

			@Override
			public void denyRequest(Creature requester, Player responder) {
				sendDuelRequestTarget(owner, target);
			}

		};
		if (owner.getResponseRequester().putRequest(50030, responseHandler)) {
			PacketSendUtility.sendPacket(owner, new SM_QUESTION_WINDOW(50030, 0, 0, target.getName()));
		}
	}
	
	private void sendDuelRequestTarget(Player owner, Player target) {
		PacketSendUtility.sendPacket(target, SM_SYSTEM_MESSAGE.STR_DUEL_REQUESTED(owner.getName()));
		RequestResponseHandler responseHandler = new RequestResponseHandler(target) {

			@Override
			public void acceptRequest(Creature requester, Player responder) {
				PacketSendUtility.sendPacket(owner, SM_DUEL.SM_DUEL_STARTED(target.getObjectId()));
				PacketSendUtility.sendPacket(target, SM_DUEL.SM_DUEL_STARTED(owner.getObjectId()));
				createDuel(owner.getObjectId(), target.getObjectId());
				createTask(owner, target);
				startDuelMsg(owner, target);
			}

			@Override
			public void denyRequest(Creature requester, Player responder) {
				PacketSendUtility.sendPacket(owner, SM_SYSTEM_MESSAGE.STR_DUEL_HE_REJECT_DUEL(target.getName()));
				PacketSendUtility.sendPacket(target, SM_SYSTEM_MESSAGE.STR_DUEL_REJECT_DUEL(owner.getName()));
			}

		};
		if (target.getResponseRequester().putRequest(50028, responseHandler)) {
			PacketSendUtility.sendPacket(target, new SM_QUESTION_WINDOW(50028, 0, 0, owner.getName()));
		}
	}
	
	public void loseDuel(Player player) {
		if (!isDueling(player.getObjectId()))
			return;
		int opponnentId = duels.get(player.getObjectId());

		// player.getAggroList().clear();
		Player opponent = World.getInstance().findPlayer(opponnentId);

		if (opponent != null) {
			/**
			 * all debuffs are removed from winner, but buffs will remain Stop casting or skill use
			 */
			opponent.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
			opponent.getController().cancelCurrentSkill();
			// opponent.getAggroList().clear();

			/**
			 * cancel attacking winner by summon
			 */
			if (player.getSummon() != null) {
				//if (player.getSummon().getTarget().isTargeting(opponnentId))
				SummonsService.doMode(SummonMode.GUARD, player.getSummon(), UnsummonType.UNSPECIFIED);
			}

			/**
			 * cancel attacking loser by summon
			 */
			if (opponent.getSummon() != null) {
				//if (opponent.getSummon().getTarget().isTargeting(player.getObjectId()))
				SummonsService.doMode(SummonMode.GUARD, opponent.getSummon(), UnsummonType.UNSPECIFIED);
			}

			/**
			 * cancel attacking winner by summoned object
			 */
			if (player.getSummonedObj() != null) {
				player.getSummonedObj().getController().cancelCurrentSkill();
			}

			/**
			 * cancel attacking loser by summoned object
			 */
			if (opponent.getSummonedObj() != null) {
				opponent.getSummonedObj().getController().cancelCurrentSkill();
			}
			loseDuelMsg(player, opponent);
            PacketSendUtility.sendPacket(opponent, new SM_QUEST_ACTION(0, 0));
            PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
			PacketSendUtility.sendPacket(opponent, SM_DUEL.SM_DUEL_RESULT(DuelResult.DUEL_WON, player.getName()));
			PacketSendUtility.sendPacket(player, SM_DUEL.SM_DUEL_RESULT(DuelResult.DUEL_LOST, opponent.getName()));
		}
		removeDuel(player.getObjectId(), opponnentId);
	}

	private void createTask(Player owner, Player target) {
		Future<?> task = ThreadPoolManager.getInstance().schedule(() -> {
			if (isDueling(owner.getObjectId(), target.getObjectId())) {
				PacketSendUtility.sendPacket(owner, SM_DUEL.SM_DUEL_RESULT(DuelResult.DUEL_DRAW, owner.getName()));
				PacketSendUtility.sendPacket(target, SM_DUEL.SM_DUEL_RESULT(DuelResult.DUEL_DRAW, target.getName()));
				removeDuel(owner.getObjectId(), target.getObjectId());
				drawDuelMsg(owner, target);
			}
		}, 5 * 60 * 1000); // 5 minutes battle retail like
        PacketSendUtility.sendPacket(owner, new SM_QUEST_ACTION(0, 300));
        PacketSendUtility.sendPacket(target, new SM_QUEST_ACTION(0, 300));
		drawTasks.put(owner.getObjectId(), task);
		drawTasks.put(target.getObjectId(), task);
	}

	public boolean isDueling(int playerObjId) {
		return (duels.containsKey(playerObjId) && duels.containsValue(playerObjId));
	}

	public boolean isDueling(int playerObjId, int targetObjId) {
		return duels.containsKey(playerObjId) && duels.get(playerObjId) == targetObjId;
	}

	public void createDuel(int requesterObjId, int responderObjId) {
		duels.put(requesterObjId, responderObjId);
		duels.put(responderObjId, requesterObjId);
	}

	private void removeDuel(int requesterObjId, int responderObjId) {
		duels.remove(requesterObjId);
		duels.remove(responderObjId);
		removeTask(requesterObjId);
		removeTask(responderObjId);
	}

	private void removeTask(int playerId) {
		Future<?> task = drawTasks.get(playerId);
		if (task != null && !task.isDone()) {
			task.cancel(true);
			drawTasks.remove(playerId);
		}
	}

    private void startDuelMsg(Player owner, Player target) {
        World.getInstance().doOnAllPlayers((Player) -> {
            if (MathUtil.isInRange(owner, Player, 100)) {
                PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_DUEL_START_BROADCAST(target.getName(), owner.getName()));
            }
        });
    }

    private void loseDuelMsg(Player winner, Player loser) {
    	//TODO надо определить кто победитель
//        World.getInstance().doOnAllPlayers((Player) -> {
//            if (MathUtil.isInRange(winner, Player, 100)) {
//                PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_DUEL_STOP_BROADCAST(winner.getName(), loser.getName()));
//            }
//        });
    }

    private void drawDuelMsg(Player owner, Player target) {
        World.getInstance().doOnAllPlayers((Player) -> {
            if (MathUtil.isInRange(owner, Player, 100)) {
                PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_DUEL_TIMEOUT_BROADCAST(target.getName(), owner.getName()));
            }
        });
    }
	
	private static class SingletonHolder {

		protected static final DuelService instance = new DuelService();

	}

}