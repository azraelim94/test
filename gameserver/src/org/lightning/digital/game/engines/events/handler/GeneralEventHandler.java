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
package org.lightning.digital.game.engines.events.handler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.TeleportType;
import org.lightning.digital.game.engines.events.services.EventDetailsService;
import org.lightning.digital.game.engines.events.services.NpcPeriodicSpawnService;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.ResPlayerPositionService;
import org.lightning.digital.game.engines.events.templates.ColorAnnounce;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.models.VisibleObjectSpawner;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.items.ItemCooldown;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABNORMAL_STATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_GROUP_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
public class GeneralEventHandler implements EventHandler {

	protected static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");
	protected final long creationTime;
	protected WorldMapInstance instance;
	protected int instanceId;
	protected Integer mapId;
	protected Map<Integer, StaticDoor> doors;
	protected boolean isInstanceDestroyed = false;
	private List<Future<?>> eventTasks;
	
	protected int playersPerTeam = 2;
	protected CustomEvent eventTemplate;
	protected NpcPeriodicSpawnService npcPeriodicSpawn;
	protected ResPlayerPositionService resPositionService;
	protected EventDetailsService eventDetailsService;

	public PlayerEventRatingService ratingPoints;
	public Map<Integer, EventTeam> team = new HashMap<>();
	public Future<?> ratingTask;
	
	public GeneralEventHandler() {
		this.creationTime = System.currentTimeMillis();
		this.eventTasks = new ArrayList<>();
	}
	
	@Override
	public CustomEvent getEventTemplate() {
		return eventTemplate;
	}
	
	public List<Future<?>> getEventTasks(){
		return eventTasks;
	}
	
	@Override
	public void onEventCreate(final WorldMapInstance inst) {
		this.eventTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(this.getClass().getAnnotation(EventID.class).value());
		this.instance = inst;
		this.instanceId = instance.getInstanceId();
		this.mapId = instance.getMapId();
		this.doors = instance.getDoors();
		int totalPlayers = eventTemplate.getRegProperties().getPlayersRequired();
		int teamsRequired = eventTemplate.getRegProperties().getTeamsRequired() > 0 ? eventTemplate.getRegProperties().getTeamsRequired() : 2;
		this.playersPerTeam = totalPlayers / teamsRequired;
		sendColorAnnounces();
	}
	
	@Override
	public void onBeforeEnterEvent(Player player) {}
	
	@Override
	public void onEventDestroy() {
		this.doors.clear();
		this.team.clear();
		for (Future<?> task : getEventTasks()) {
			if (task != null && task.isDone()) {
				task.cancel(true);
				task = null;
			}
		}
		if (getRatingPoints() != null) {
			getRatingPoints().onDestroy();
			getRatingPoints().clear();
		}
	}
	
	@Override
	public void onEnterEvent(Player player) {
		player.getEventSettings().setInEventLocation(true);
		removeCooldowns(player);
	}
	
	@Override
	public void onLeaveEvent(final Player player) {
		player.getEventSettings().setInEventLocation(false);
		endTimer(player);
		//Legion name update
		if (player.getLegion() != null) {
			Legion legion = player.getLegion();
			AionServerPacket packet = new SM_LEGION_UPDATE_TITLE(player.getObjectId(), legion.getLegionId(), legion.getLegionName(), player.getLegionMember().getRank().getRankId());
			PacketSendUtility.broadcastPacket(player, packet, true);
		}
		else
			PacketSendUtility.broadcastPacket(player, new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, "", 2), true);
	}
	
	@Override
	public void onPlayerLogOut(Player player) {}

	@Override
	public void onExitEvent(Player player) {}
	
	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		if (victim.getAggroList().getMostPlayerDamage() != null) {
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		}
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		Player killer = null;
		if (lastAttacker instanceof Player) {
			killer = (Player) lastAttacker;
			onPvpKillAction(victim, killer);
		} else if (lastAttacker.getMaster() instanceof Player) {
			killer = (Player) lastAttacker.getMaster();
			onPvpKillAction(victim, killer);
		}
		boolean showPacket = victim.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(victim, new SM_DIE(victim.canUseRebirthRevive(), victim.haveSelfRezItem(), 0, 8));
		}
		onDiePlayerAction(victim, killer);
		return true;
	}
	
	// action on kill player
	public void onPvpKillAction(Player victim, Player killer) {}
	
	//action on die player
	public void onDiePlayerAction(Player victim, Player killer) {}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		player.getGameStats().updateStatsAndSpeedVisually();
		player.setIsFlyingBeforeDeath(false);
		onReviveAction(player);
		player.getKnownList().doUpdate();
		return true;
	}

	public void onReviveAction(Player player) {}
	
	/**
	 * Spawns
	 */
	@Override
	public VisibleObject spawnEventObject(int npcId, float x, float y, float z, byte heading, int respawnTime, int staticId) {
		SpawnTemplate spawnTemplate = SpawnEngine.addNewSpawn(instance.getMapId(), npcId, x, y, z, heading, respawnTime);
		spawnTemplate.setStaticId(staticId);
		spawnTemplate.setCustomEventTemplate(eventTemplate);;
		NpcTemplate npcTemplate = null;
		if (eventTemplate.getNpcData() != null) {
			npcTemplate = eventTemplate.getNpcData().getNpcTemplate(npcId);
		}
		if (npcTemplate == null) {
			npcTemplate = DataManager.NPC_DATA.getNpcTemplate(npcId);
		}
		if (eventTemplate.getNpcData() != null && eventTemplate.getNpcDropData() != null) {
			if (eventTemplate.getNpcData().getNpcTemplate(npcId) != null) {
				NpcDrop npcDrop = eventTemplate.getNpcDropData().getNpcDrop(npcId);
				if (npcDrop != null)
					npcTemplate.setNpcDrop(npcDrop);
			}
		} 
		else {
			NpcDrop npcDrop = DataManager.NPC_DROP_DATA.getNpcDrop(npcId);
			npcTemplate.setNpcDrop(npcDrop);
		}
		return VisibleObjectSpawner.spawnEventNpc(spawnTemplate, npcTemplate, instance.getInstanceId());
	}
	
	public VisibleObject spawnEventObject(int npcId, float x, float y, float z, byte heading, int staticId) {
		return spawnEventObject(npcId, x, y, z, heading, 0, staticId);
	}
	
	public VisibleObject spawnEventObject(int npcId, float x, float y, float z, byte heading) {
		return spawnEventObject(npcId, x, y, z, heading, 0, 0);
	}
	
	public VisibleObject spawnEventObject(int npcId, float x, float y, float z) {
		return spawnEventObject(npcId, x, y, z, (byte) 0, 0, 0);
	}
	
	public void spawnEventObject(int npcId, float x, float y, float z, String walkerId, boolean isRun) {
		Npc npc = (Npc) spawnEventObject(npcId, x, y, z, (byte) 0, 0, 0);
		setWalkerNpc(npc, walkerId, isRun);
	}
	
	public void spawnScheduleEventObject(int npcId, float x, float y, float z, byte heading, int delay) {
		ThreadPoolManager.getInstance().schedule(() -> {
			spawnEventObject(npcId, x, y, z, heading, 0, 0);
		}, delay);
	}
	
	public void spawnScheduleEventObject(int npcId, float x, float y, float z, byte heading, int delay, int period) {
		getEventTasks().add(ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			spawnEventObject(npcId, x, y, z, heading, 0, 0);
		}, delay, period));
	}

	public void spawnEventObject(List<Npc> npcs, List<Future<?>> tasks, int npcId, float x, float y, float z, byte h, int time) {
		spawnEventObject(npcs, tasks, npcId, x, y, z, h, time, "", false);
	}
	
	public void spawnEventObject(List<Npc> npcs, List<Future<?>> tasks, int npcId, float x, float y, float z, byte h, int time, String walkerId, boolean isRun) {
		tasks.add(ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				Npc npc = (Npc) spawnEventObject(npcId, x, y, z, h, 0, 0);
				npcs.add(npc);
				setWalkerNpc(npc, walkerId, isRun);
			}
		}, time));
	}
	
	/**
	 * Teleport
	 */
	public void teleportToEvent(Player player, CustomEvent event, WorldMapInstance instance, float x, float y, float z, byte h, TeleportAnimation animation) {
		TeleportService2.teleportTo(player, event.getWorldId(), instance.getInstanceId(), x, y, z, (byte) h, animation);
	}
	
	public void teleportToEvent(Player player, CustomEvent event, WorldMapInstance instance, float x, float y, float z, byte h) {
		TeleportService2.teleportTo(player, event.getWorldId(), instance.getInstanceId(), x, y, z, (byte) h, TeleportAnimation.BEAM_ANIMATION);
	}
	
	public void teleportToEvent(Player player, CustomEvent event, WorldMapInstance instance, float x, float y, float z) {
		TeleportService2.teleportTo(player, event.getWorldId(), instance.getInstanceId(), x, y, z, (byte) player.getHeading(), TeleportAnimation.BEAM_ANIMATION);
	}
	
	public void teleportToEvent(Player player, float x, float y, float z, byte h, TeleportAnimation animation) {
		TeleportService2.teleportTo(player, this.eventTemplate.getWorldId(), instance.getInstanceId(), x, y, z, (byte) h, animation);
	}
	
	public void teleportToEvent(Player player, float x, float y, float z, byte h) {
		TeleportService2.teleportTo(player, this.eventTemplate.getWorldId(), instance.getInstanceId(), x, y, z, (byte) h, TeleportAnimation.BEAM_ANIMATION);
	}
	
	public void teleportToEvent(Player player, float x, float y, float z) {
		TeleportService2.teleportTo(player, this.eventTemplate.getWorldId(), instance.getInstanceId(), x, y, z, (byte) player.getHeading(), TeleportAnimation.BEAM_ANIMATION);
	}
	
	public void teleportToEvent(Player player, TeleportType teleportType) {
		Point point = null;
		switch(teleportType) {
			case NORMAL:
				point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				break;
			case RACE:
				if (player.getRace() == Race.ELYOS)
					point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				else if (player.getRace() == Race.ASMODIANS)
					point = this.eventTemplate.getEntryPoints().getPoints().get(1);
				break;
			case RANDOM:
				int index = Rnd.get(0, this.eventTemplate.getEntryPoints().getPoints().size() - 1);
				point = this.eventTemplate.getEntryPoints().getPoints().get(index);
				break;
			default:
				point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				break;
		}
		TeleportService2.teleportToEvent(player, this.eventTemplate.getWorldId(), instance.getInstanceId(), point.getX(), point.getY(), point.getZ(), (byte) point.getH());
	}

	@Override
	public void teleportToEventStart(Player player) {
		Point point = null;
		switch(eventTemplate.getRegProperties().getTeleportType()) {
			case NORMAL:
				point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				break;
			case RACE:
				if (player.getRace() == Race.ELYOS)
					point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				else if (player.getRace() == Race.ASMODIANS)
					point = this.eventTemplate.getEntryPoints().getPoints().get(1);
				break;
			case RANDOM:
				int index = Rnd.get(0, this.eventTemplate.getEntryPoints().getPoints().size() - 1);
				point = this.eventTemplate.getEntryPoints().getPoints().get(index);
				break;
			default:
				point = this.eventTemplate.getEntryPoints().getPoints().get(0);
				break;
		}
		TeleportService2.teleportToEvent(player, this.eventTemplate.getWorldId(), instance.getInstanceId(), point.getX(), point.getY(), point.getZ(), (byte) point.getH());
	}
	
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) { //REMOVE
		if (this.eventTemplate != null) {
//			if (skill.getSkillTemplate().isDeityAvatar()) {
//				if (!this.eventTemplate.isAllowAvatarSkills()) {
//					return false;
//				}
//			}
		}
		return true;
	}

	@Override
	public boolean canUseItem(Player player, Item item) { //REMOVE
		return true;
	}

//	@Override
//	public boolean isPublicChatEnabled() { //REMOVE
//		if (this.eventTemplate != null) {
//			return this.eventTemplate.isPublicChatEnabled();
//		}
//		return true;
//	}
//
//	@Override
//	public boolean isPrivateChatEnabled() { //REMOVE
//		if (this.eventTemplate != null) {
//			return this.eventTemplate.isPrivateChatEnabled();
//		}
//		return true;
//	}

	@Override
	public void onApplyEffect(Creature effector, Creature effected, int skillId) {

	}

	@Override
	public void onHeal(Player effector, Player effected, int value) {

	}

	protected void removeCooldowns(Player player) {
		List<Integer> delayIds = new ArrayList<Integer>();
		if (player.getSkillCoolDowns() != null) {
			long currentTime = System.currentTimeMillis();
			for (Entry<Integer, Long> en : player.getSkillCoolDowns().entrySet())
				delayIds.add(en.getKey());

			for (Integer delayId : delayIds) {
				boolean shouldReset = true;
				for (Integer skillID : DataManager.SKILL_DATA.getSkillsForCooldownId(delayId)) {
					SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillID);
					if (st == null)
						continue;
					if (st.isDeityAvatar()) {
						shouldReset = false;
						break;
					}
					if (st.getStartconditions() != null && st.getDpCondition() != null) {
						shouldReset = false;
						break;
					}
				}

				if (shouldReset)
					player.setSkillCoolDown(delayId, currentTime);
			}

			delayIds.clear();
			PacketSendUtility.sendPacket(player, new SM_SKILL_COOLDOWN(player.getSkillCoolDowns()));
		}

		if (player.getItemCoolDowns() != null) {
			for (Entry<Integer, ItemCooldown> en : player.getItemCoolDowns().entrySet()) {
				if (en.getKey() == 11)
					delayIds.add(en.getKey());
				else if (en.getKey() == 12)
					delayIds.add(en.getKey());
				else if (en.getKey() == 14)
					delayIds.add(en.getKey());
			}

			for (Integer delayId : delayIds)
				player.addItemCoolDown(delayId, 0, 0);

			delayIds.clear();
			PacketSendUtility.sendPacket(player, new SM_ITEM_COOLDOWN(player.getItemCoolDowns()));
		}
	}

	protected void announce(Object... msg) {
		try {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, msg);
			}
		} catch (Exception e) {
			log.error("Error in GeneralEventHandler.announce", e);
		}
	}
	
	protected void sendTimer(Player player, int timeSeconds) {
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, timeSeconds));
	}
	
	public void endTimer(Player player) {
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
	}

	protected void setGroupTypeIfNot(PlayerGroup group, TeamType type) {
		if (group == null)
			return;
		if (group.getTeamType() == type)
			return;
		group.setTeamType(type);
		group.sendPacket(new SM_GROUP_INFO(group));
	}

	protected void setAllianceTypeIfNot(PlayerAlliance alliance, TeamType type) {
		if (alliance == null)
			return;
		if (alliance.getTeamType() == type)
			return;
		alliance.setTeamType(type);
		alliance.sendPacket(new SM_ALLIANCE_INFO(alliance));
	}

	public void applyRoot(Player player) {
		player.getEffectController().setAbnormal(AbnormalState.ROOT.getId());
		PacketSendUtility.sendPacket(player,
				new SM_ABNORMAL_STATE(player, player.getEffectController().getAbnormalEffectsToShow(),
						player.getEffectController().getAbnormals(), SkillTargetSlot.FULLSLOTS));
	}

	public void cancelRoot(Player player) {
		player.getEffectController().unsetAbnormal(AbnormalState.ROOT.getId());
		PacketSendUtility.sendPacket(player,
				new SM_ABNORMAL_STATE(player, player.getEffectController().getAbnormalEffectsToShow(),
						player.getEffectController().getAbnormals(), SkillTargetSlot.FULLSLOTS));
	}

	public void openAllDoors() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (StaticDoor door : instance.getDoors().values()) {
				door.setOpen(true);
			}
		}, 5 * 1000);
	}

	public void periodicDamage(Player player) {
		player.getController().addTask(TaskId.PERIODIC_DAMAGE,
				ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
					if (player.getWorldId() == instance.getMapId()) {
						TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
								"Вы находитесь в запрещенной зоне и получаете урон. Рекомендуем выйти из этой зоны.",
								"You are in the forbidden zone and take damage. Recommended to leave this zone.");
						if (!player.getLifeStats().isAlreadyDead()) {
							if (!player.isInvul()) {
								player.getLifeStats().reduceHp(1000, player);
							}
						} else {
							cancelPeriodicDamage(player);
						}
					} else {
						cancelPeriodicDamage(player);
					}
				}, 3 * 1000, 1000));
	}

	public void cancelPeriodicDamage(Player player) {
		if (player.getController().getTask(TaskId.PERIODIC_DAMAGE) != null) {
			player.getController().cancelTask(TaskId.PERIODIC_DAMAGE);
		}
	}

	public void onEventSoloTeam(Player player, Map<Integer, EventTeam> team) {
		if (!team.containsKey(player.getObjectId())) {
			switch (team.size()) {
			case 0:
				team.put(player.getObjectId(), EventTeam.RED);
				player.getEventSettings().setEventTeam(EventTeam.RED);
				TranslationService.getInstance().sendColorMessage(player, Color.RED, "Вы присоеденились к RED team.",
						"You joined the RED team.");
				break;
			case 1:
				team.put(player.getObjectId(), EventTeam.BLUE);
				player.getEventSettings().setEventTeam(EventTeam.BLUE);
				TranslationService.getInstance().sendColorMessage(player, Color.BLUE, "Вы присоеденились к BLUE team.",
						"You joined the BLUE team.");
				break;
			}
		}
	}

	public void onEnterEventTeam(Player player) {
		if (team.containsKey(player.getCurrentTeam().getObjectId())) {
			return;
		}
		switch (team.size()) {
		case 0:
			team.put(player.getCurrentTeam().getObjectId(), EventTeam.RED);
			for (Player member : player.getCurrentTeam().getMembers()) {
				member.getEventSettings().setEventTeam(EventTeam.RED);
				TranslationService.getInstance().sendColorMessage(member, Color.RED, "Вы присоеденились к RED team.",
						"You joined the RED team.");
			}
			break;
		case 1:
			team.put(player.getCurrentTeam().getObjectId(), EventTeam.BLUE);
			for (Player member : player.getCurrentTeam().getMembers()) {
				member.getEventSettings().setEventTeam(EventTeam.BLUE);
				TranslationService.getInstance().sendColorMessage(member, Color.BLUE, "Вы присоеденились к BLUE team.",
						"You joined the BLUE team.");
			}
			break;
		}
	}

	public void onTeleportEventTeam(Player player) {
		Point point = null;
		switch (player.getEventSettings().getEventTeam()) {
		case RED:
			point = eventTemplate.getEntryPoints().getPoints().get(0);
			break;
		case BLUE:
			point = eventTemplate.getEntryPoints().getPoints().get(1);
			break;
		}
		if (point == null) {
			log.error("GeneralEventHandler.onTeleportTeam error");
			return;
		}
		TeleportService2.teleportTo(player, eventTemplate.getWorldId(), instance.getInstanceId(), point.getX(),
				point.getY(), point.getZ(), point.getH());
	}

	/**
	 * Rating system
	 */
	public PlayerEventRatingService getRatingPoints() {
		return ratingPoints;
	}

	public void setRatingPoints(PlayerEventRatingService ratingPoints) {
		this.ratingPoints = ratingPoints;
	}

	public void removePremiumBuff(Player player) {
		if (player.isPremium()) {
			PrivilegesService.getInstance().removePremiumBuff(player);
			player.getEventSettings().setRemovePremiumBuff(true);
		}
	}

	public void returnPremiumBuff(Player player) {
		if (player.isPremium()) {
			PrivilegesService.getInstance().setPremiumBuff(player);
		}
	}

	@Override
	public void onPlayerLogin(Player player) {
	}

	@Override
	public void onOpenDoor(int door) {
	}

	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
	}
	
	@Override
	public void onEnterZone(Npc npc, ZoneInstance zone) {
	}

	@Override
	public void onLeaveZone(Player player, ZoneInstance zone) {
	}

	@Override
	public void onPlayMovieEnd(Player player, int movieId) {
	}
	
	protected Npc getNpc(int npcId) {
		return instance.getNpc(npcId);
	}

	protected void sendMsg(int msg, int Obj, boolean isShout, int color) {
		sendMsg(msg, Obj, isShout, color, 0);
	}

	protected void sendMsg(int msg, int Obj, boolean isShout, int color, int time) {
		NpcShoutsService.getInstance().sendMsg(instance, msg, Obj, isShout, color, time);
	}

	protected void sendMsg(int msg) {
		sendMsg(msg, 0, false, 25);
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
	}
	
	@Override
	public void onAggro(Npc npc) {
	}

	@Override
	public void onDropRegistered(Npc npc) {
	}

	@Override
	public void onGather(Player player, Gatherable gatherable) {
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
	}

	@Override
	public void onLeaveTeam(Player player) {
		
	}

	@Override
	public void onAddAp(Player player, int value) {

	}

	@Override
	public void onStartEventDestroy() {
		
	}
	
	@Override
	public void onAttack(Creature attacked, Creature attacker, int damage) {
		
	}
	
	@Override
	public void onEndEffect(Creature effector, Creature effected, int skillId) {
		
	}

	@Override
	public boolean canStartUseItem(Player player, Npc npc) { //REMOVE
		return true;
	}
	
	@Override
	public boolean isInSameTeamOverriden() {
		return false;
	}

	@Override
	public boolean isInSameTeam(Player p1, Player p2) {
		return false;
	}
	
	@Override
	public boolean isSpeakingBetweenFactionsEnabled() {
		return CustomConfig.SPEAKING_BETWEEN_FACTIONS;
	}

	@Override
	public boolean isPlayerNameOverride(Player player) {
		return false;
	}

	@Override
	public boolean isPlayerNameOnKillOverride(Player player) {
		return false;
	}

	@Override
	public boolean isLegionNameOverride(Player player) {
		return false;
	}

	@Override
	public boolean isTitleOverride(Player player) {
		return false;
	}

	@Override
	public boolean isAbyssRankOverride(Player player) {
		return false;
	}

	@Override
	public boolean isApRewardOverride(Player killer, Player victim) {
		return false;
	}

	@Override
	public boolean isApLossOverride(Player killer, Player victim) {
		return false;
	}

	@Override
	public boolean isMorphOverride(Player player) {
		return false;
	}

	@Override
	public String getPlayerName(Player player) {
		return player.getName();
	}

	@Override
	public String getPlayerNameOnKill(Player player) {
		return player.getName();
	}

	@Override
	public String getLegionName(Player player) {
		return player.isLegionMember() ? player.getLegion().getLegionName() : "";
	}

	@Override
	public int getTitleId(Player player) {
		return player.getCommonData().getTitleId();
	}

	@Override
	public int getAbyssRank(Player player) {
		return player.getAbyssRank().getRank().getId();
	}

	@Override
	public int getApReward(Player killer, Player victim) {
		return 0;
	}

	@Override
	public int getApLoss(Player killer, Player victim) {
		return 0;
	}

	@Override
	public int getMorphId(Player player) {
		return 0;
	}

	@Override
	public void onSeeVisibleObject(Player player, VisibleObject object) {		
	}

	@Override
	public float getItemUseCooldownRate(ItemTemplate template) {
		return template.getUseLimits().getDelayTime();
	}

	@Override
	public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
		return 1f;
	}

	@Override
	public int getEffectDuration(Player player, Effect effect) {
		return effect.getDuration();
	}

	@Override
	public boolean handleChatMessage(Player player, String message) {
		return false;
	}

	@Override
	public boolean canSummonAttack(Player owner, Summon summon) { //remove
		return true;
	}

	@Override
	public boolean canSummonCastspell(Player owner, Summon summon) { //REMOVE
		return true;
	}

	@Override
	public boolean canSummonCommand(Player owner, Summon summon) { //REMOVE
		return true;
	}
	
	@Override
	public void onRegisterOnEvent(Player player) {
		
	}
	
	@Override
	public TribeClass getTribe(Player player) {
		return null;
		
	}
	
	@Override
	public byte getNpcLevel(Npc npc) {
		return 0;
	}
	
	public boolean checkHWID(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getHddSerial() == null || b.getClientConnection().getHddSerial() == null)
			return true;
		if(a.getClientConnection().getHddSerial().equals(b.getClientConnection().getHddSerial()))
			return false;
		else
			return true;
	}
	
	public boolean checkMAC(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getMacAddress() == null || b.getClientConnection().getMacAddress() == null)
			return true;
		if(a.getClientConnection().getMacAddress().equals(b.getClientConnection().getMacAddress()))
			return false;
		else
			return true;
	}
	
	public boolean checkIP(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getIP() == null || b.getClientConnection().getIP() == null)
			return true;
		if(a.getClientConnection().getIP().equals(b.getClientConnection().getIP()))
			return false;
		else
			return true;
	}

	@Override
	public boolean canActionItems(Player player, Item item, int eventId) {  //REMOVE
		return false;
	}

	@Override
	public void actionItems(Player player, Item item, int eventId) {	
	}

	@Override
	public void onPortalDialog() {
		// TODO Auto-generated method stub
		
	}
	
	public void openDoor(int doorId) {
		StaticDoor door = instance.getDoors().get(doorId);
		if (door != null)
			door.setOpen(true);
	}
	
	public void sendMsg(String str) {
		instance.doOnAllPlayers((Player) -> {
			PacketSendUtility.sendMessage(Player, str);
		});
	}

	public void sendPacket(AionServerPacket packet) {
		instance.doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, packet);
		});
	}
	
	public void debug(Object msg) {
		System.out.println(msg);
	}

	@Override
	public boolean canOpenDoor(StaticDoor door) { //remove
		return false;
	}
	
	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time) {
		sp(npcId, x, y, z, h, 0, time);
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int staticId, final int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				spawnEventObject(npcId, x, y, z, h, 0, staticId);
			}
		}, time);
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time, final String walkerId) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				Npc npc = (Npc)spawnEventObject(npcId, x, y, z, h, 0, 0);
				npc.getSpawn().setWalkerId(walkerId);
				WalkManager.startWalking((NpcAI2) npc.getAi2());
			}
		}, time);
	}

	protected void sendMsgByRace(final int msg, final Race race, int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			instance.doOnAllPlayers((Player) -> {
				if (Player.getRace().equals(race) || race.equals(Race.PC_ALL)) {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(msg));
				}
			});
		}, time);
	}

	@Override
	public void onLeaveZone(Npc npc, ZoneInstance zone) {
	}
	
    public void despawnNpc(final Npc npc) {
		if (npc != null)
			npc.getController().onDelete();
	}

	public void despawnNpcs(final List<Npc> npcs) {
		for (Npc npc : npcs) {
			if (npc != null)
				npc.getController().onDelete();
		}
	}

	public void killNpc(Npc npc) {
		if (npc != null && !npc.getLifeStats().isAlreadyDead())
			npc.getController().onDie(npc);
	}
	

	
	public void despawnList(List<Npc> npcs) {
		for (Npc npc : npcs) {
			npc.getController().onDelete();
		}
		npcs.clear();
	}

	public void setWalkerNpc(Npc npc, String walkerId, boolean isRun) {
		if (!walkerId.isEmpty()) {
			npc.getSpawn().setWalkerId(walkerId);
			WalkManager.startWalking((NpcAI2) npc.getAi2());
			if (isRun)
				npc.setState(1);
			else 
				npc.setState(CreatureState.WALKING);
			PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
		}		
	}
	
	protected void stopTask(List<Future<?>> tasks) {
		Iterator<Future<?>> iterList = tasks.iterator();
		while (iterList.hasNext()) {
			Future<?> future = iterList.next();
			if (!future.isCancelled())
				future.cancel(true);
			
			iterList.remove();
		}
		if (tasks != null)
			tasks.clear();
	}

	@Override
	public void onEvent(Object... args) {
	}

	@Override
	public void onEnterRestZone(Npc npc) {
	}
	
	@Override
	public void onAFK(Player player) {
	}

	@Override
	public boolean canUseHealEffect(Npc npc, Skill skill) {
		return false;
	}
	
	private void sendColorAnnounces() {
		if (eventTemplate.getColorAnnounces() == null) {
			return;
		}
		for (ColorAnnounce ac : eventTemplate.getColorAnnounces().getAds()) {
			eventTasks.add(ThreadPoolManager.getInstance().schedule(() -> {
				instance.doOnAllPlayers((Player) -> {
					if (Player.getLanguage() == ac.getLang()) {
						TranslationService.getInstance().sendColorMessageOnCenter(Player, ac.getColor(), ac.getText());
					}
				});
			}, ac.getTimeToMills()));
		}
		
	}
	
	public void endEvent(Player player) {
		if (player == null)
			return;
		ThreadPoolManager.getInstance().schedule(() -> {
			if(player.getLifeStats().isAlreadyDead())
				onRevive(player, 0);
			cancelRoot(player);
			TeleportService2.teleportFromEvent(player);
		}, 5000);
	}

	@Override
	public void rewardWinner(Player player) {}

	@Override
	public void rewardLooser(Player player) {}

	@Override
	public void rewardDraw(Player player) {}

	@Override
	public void rewardLeaver(Player player) {}
	
}
