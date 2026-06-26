/*
 * This file is part of aion-lightning <aion-lightning.org>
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
package org.lightning.digital.game.handlers.instances;

import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAY_MOVIE;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;

/**
 * @author xTz, Gigi
 */
@InstanceID(300230000)
public class KromedesTrialInstance extends GeneralInstanceHandler {

	private int skillId;
	private List<Integer> movies = new ArrayList<Integer>();
	private boolean isSpawned = false;
	private AtomicBoolean teleportEnabled = new AtomicBoolean();

	@Override
	public void onEnterInstance(Player player) {
		if (movies.contains(453)) {
			SkillEngine.getInstance().applyEffectDirectly(skillId, player, player, 0);
			return;
		}
		skillId = player.getRace() == Race.ASMODIANS ? 19270 : 19220;
		sendMovie(player, 453);
	}

	@Override
	public void onLeaveInstance(Player player) {
		removeItems(player);
	}

	@Override
	public void onPlayerLogOut(Player player) {
		player.setTransformed(false);
	}

	@Override
	public void onPlayMovieEnd(Player player, int movieId) {
		Storage storage = player.getInventory();
		switch (movieId) {
			case 453:
				SkillEngine.getInstance().applyEffectDirectly(skillId, player, player, 0);
				break;
			case 454:
				Npc npc1 = getNpc(730308);
				if (npc1 != null && MathUtil.isIn3dRange(player, npc1, 20)) {
					storage.decreaseByItemId(185000109, storage.getItemCountByItemId(185000109));
					teleportEnabled.compareAndSet(false, true);
					TeleportService2.teleportTo(player, mapId, 687.56116f, 681.68225f, 200.28648f, (byte) 30);
				}
				break;
		}
	}

	
	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
		if (zone.getAreaTemplate().getZoneName() == ZoneName.get("MANOR_ENTRANCE_300230000")) {
			sendMovie(player, 462);
		} else if (zone.getAreaTemplate().getZoneName() == ZoneName.get("KALIGA_TREASURY_300230000")) {
			if (!isSpawned) {
				isSpawned = true;
				
				// If player is running quest 18602 (Elyos) or 28602 (Asmodians) spawn is Shadow Judge Kaliga [ID: 217005] 
				int questId = 0;
				if(player.getRace() == Race.ELYOS) {
					questId = 18602;
				} else if(player.getRace() == Race.ASMODIANS) {
					questId = 28602;
				}
				QuestState qs = player.getQuestStateList().getQuestState(questId);
				if(qs != null && qs.getStatus() == QuestStatus.START) {
					int var = qs.getQuestVarById(0);
					
					if(var == 3) {
						spawn(217005, 669.214f, 774.387f, 216.88f, (byte) 60);
						return;
					}
				}
				
				Npc npc1 = getNpc(217002);
				Npc npc2 = getNpc(217000);
				Npc npc3 = getNpc(216982);
				if (isDead(npc1) && isDead(npc2) && isDead(npc3)) {
					spawn(217005, 669.214f, 774.387f, 216.88f, (byte) 60);
					spawn(217001, 663.8805f, 779.1967f, 216.26213f, (byte) 60);
					spawn(217003, 663.0468f, 774.6116f, 216.26215f, (byte) 60);
					spawn(217004, 663.0468f, 770.03815f, 216.26212f, (byte) 60);
				} else {
					spawn(217006, 669.214f, 774.387f, 216.88f, (byte) 60);
				}
			}
		}
	}

	private boolean isDead(Npc npc) {
		return (npc == null || npc.getLifeStats().isAlreadyDead());
	}

	private void sendMovie(Player player, int movie) {
		if (!movies.contains(movie)) {
			movies.add(movie);
			PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, movie));
		}
	}

	@Override
	public void onInstanceDestroy() {
		movies.clear();
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
			player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	@Override
	public boolean onRevive(Player player) {
		WorldMap map = World.getInstance().getWorldMap(player.getWorldId());
		if (map == null) {
			PlayerReviveService.bindRevive(player);
			return true;
		}
		PlayerReviveService.revive(player, 25, 25, true, 0);
		PacketSendUtility.sendPacket(player, STR_REBIRTH_MASSAGE_ME);
		player.getGameStats().updateStatsAndSpeedVisually();
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		PacketSendUtility.sendPacket(player, new SM_MOTION(player.getObjectId(), player.getMotions().getActiveMotions()));
		TeleportService2.teleportTo(player, player.getWorldId(), 248, 244, 189);
		SkillEngine.getInstance().applyEffectDirectly(skillId, player, player, 0);
		player.unsetResPosState();
		return true;
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		if (npc.getNpcId() == 730308 ) {
			if (teleportEnabled.get()) {
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(npc.getObjectId(), 0));
				TeleportService2.teleportTo(player, mapId, 687.56116f, 681.68225f, 200.28648f, (byte) 30, TeleportAnimation.BEAM_ANIMATION);
			}
			else if (player.getInventory().getItemCountByItemId(185000109) > 0 ) {
				PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, 454));
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(npc.getObjectId(), 0));
			}
			else
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(npc.getObjectId(), 27));
		}
	}
  
	// Removes all instance items
	private void removeItems(Player player) {
		// Temple Vault Door Key		185000098
		// Dungeon Grate Key				185000099
		// Dungeon Door Key					185000100
		// Secret Safe Key					185000101
		// Relic Key								185000109
		int items[] = {185000098, 185000099, 185000100, 185000101, 185000109};
		Storage storage = player.getInventory();
		for (int item : items) {
			storage.decreaseByItemId(item, storage.getItemCountByItemId(item));
		}
		player.getEffectController().removeEffect(skillId);
	}
}
