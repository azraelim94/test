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
package org.lightning.digital.game.services;

import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.NpcShoutData;
import org.lightning.digital.game.engines.ai.AITemplate;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npcshout.NpcShout;
import org.lightning.digital.game.model.templates.npcshout.ShoutEventType;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * This class is handling NPC shouts
 * 
 * @author Rolandas
 */
public class NpcShoutsService {

	private static final Logger log = LoggerFactory.getLogger(NpcShoutsService.class);

	NpcShoutData shoutsCache = DataManager.NPC_SHOUT_DATA;

	private NpcShoutsService() {
		for (Npc npc : World.getInstance().getNpcs()) {
			final int npcId = npc.getNpcId();
			final int worldId = npc.getSpawn().getWorldId();
			final int objectId = npc.getObjectId();

			if (!shoutsCache.hasAnyShout(worldId, npcId, ShoutEventType.IDLE))
				continue;

			final List<NpcShout> shouts = shoutsCache.getNpcShouts(worldId, npcId, ShoutEventType.IDLE, null, 0);
			if (shouts.size() == 0)
				continue;

			int defaultPollDelay = Rnd.get(180, 360) * 1000;
			for (NpcShout shout : shouts) {
				if (shout.getPollDelay() != 0 && shout.getPollDelay() < defaultPollDelay)
					defaultPollDelay = shout.getPollDelay();
			}

			ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				AionObject npcObj = World.getInstance().findVisibleObject(objectId);
				if (npcObj != null && npcObj instanceof Npc) {
					Npc npc2 = (Npc) npcObj;
					// check if AI overrides
					if (!npc2.getAi2().poll(AIQuestion.CAN_SHOUT))
						return;
					int randomShout = Rnd.get(shouts.size());
					NpcShout shout = shouts.get(randomShout);
					if (shout.getPattern() != null && !((AITemplate) npc2.getAi2())
							.onPatternShout(ShoutEventType.IDLE, shout.getPattern(), 0)) {
						return;
					}
					Iterator<Player> iter = npc2.getKnownList().getKnownPlayers().values().iterator();
					while (iter.hasNext()) {
						Player kObj = iter.next();
						if (kObj.getLifeStats().isAlreadyDead())
							return;
						shout(npc2, kObj, shout, 0);
					}
				}
			}, 0, defaultPollDelay);
		}
	}

	public void shout(Npc owner, Creature target, List<NpcShout> shouts, int delaySeconds, boolean isSequence) {
		if (owner == null || shouts == null)
			return;
		if (shouts.size() > 1) {
			if (isSequence) {
				int nextDelay = 5;
				for (NpcShout shout : shouts) {
					if (delaySeconds == -1) {
						shout(owner, target, shout, nextDelay);
						nextDelay += 5;
					} else {
						shout(owner, target, shout, delaySeconds);
						delaySeconds = -1;
					}
				}
			} else {
				int randomShout = Rnd.get(shouts.size());
				shout(owner, target, shouts.get(randomShout), delaySeconds);
			}
		} else if (shouts.size() == 1)
			shout(owner, target, shouts.get(0), delaySeconds);
	}

	public void shout(Npc owner, Creature target, NpcShout shout, int delaySeconds) {
		if (owner == null || shout == null)
			return;

		Object param = shout.getParam();

		if (target instanceof Player) {
			Player player = (Player) target;
			if ("username".equals(param))
				param = player.getName();
			else if ("userclass".equals(param))
				param = (240000 + player.getCommonData().getPlayerClass().getClassId()) * 2 + 1;
			else if ("usernation".equals(param)) {
				log.warn("Shout with param 'usernation' is not supported");
				return;
			} else if ("usergender".equals(param))
				param = (902012 + player.getCommonData().getGender().getGenderId()) * 2 + 1;
			else if ("mainslotitem".equals(param)) {
				Item weapon = player.getEquipment().getMainHandWeapon();
				if (weapon == null)
					return;
				param = weapon.getItemTemplate().getNameId();
			} else if ("quest".equals(shout.getPattern())) {
				delaySeconds = 0;
			}
		}

		if ("target".equals(param) && target != null) {
			param = target.getObjectTemplate().getName();
		}

		owner.shout(shout, target, param, delaySeconds);
	}

	public void sendMsg(Npc npc, int msg, int Obj, int color, int delay) {
		sendMsg(npc, null, msg, Obj, false, color, delay);
	}

	public void sendMsg(Npc npc, int msg, int Obj, boolean isShout, int color, int delay) {
		sendMsg(npc, null, msg, Obj, isShout, color, delay);
	}

	public void sendMsg(Npc npc, int msg, int delay) {
		sendMsg(npc, null, msg, 0, false, 25, delay);
	}

	public void sendMsg(Npc npc, int msg) {
		sendMsg(npc, null, msg, 0, false, 25, 0);
	}

	public void sendMsg(WorldMapInstance instance, int msg, int Obj, boolean isShout, int color, int delay) {
		sendMsg(null, instance, msg, Obj, isShout, color, delay);
	}

	public void sendMsg(WorldMapInstance instance, int msg, int delay) {
		sendMsg(null, instance, msg, 0, false, 25, delay);
	}

	public void sendMsg(final Npc npc, final WorldMapInstance instance, final int msg, final int Obj,
			final boolean isShout, final int color, int delay) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (npc != null && npc.isSpawned()) {
				npc.getKnownList().doOnAllPlayers((Player) -> {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(isShout, msg, Obj, color));
				});
			} else if (instance != null) {
				instance.doOnAllPlayers((Player) -> {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(isShout, msg, Obj, color));
				});
			}
		}, delay);
	}

	public void sendMsg(WorldMap map, int msg, int Obj, boolean isShout, int color, int delay, int unk) {
		sendMsg(null, map, msg, Obj, isShout, color, delay, unk);
	}

	public void sendMsg(WorldMap map, int msg, int delay, int unk) {
		sendMsg(null, map, msg, 0, false, 25, delay, unk);
	}
	
	public void sendMsg(final Npc npc, final WorldMap map, final int msg, final int Obj, final boolean isShout, final int color, int delay, int unk) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (npc != null && npc.isSpawned()) {
				npc.getKnownList().doOnAllPlayers((Player) -> {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(isShout, msg, Obj, color, new Object[0]));
				});
			} else if (map != null) {
				World.getInstance().doOnAllPlayers((Player) -> {
					if (Player.getWorldId() == map.getMapId())
						PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(isShout, msg, Obj, color, new Object[0])); 
				});
			} 
		}, delay);
	}

	public static final NpcShoutsService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final NpcShoutsService instance = new NpcShoutsService();
	}

}
