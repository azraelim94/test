/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.controllers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Future;

import javax.annotation.Nonnull;

import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.PlayerInitialData;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.world.WorldService;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Kisk;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Pet;
import org.lightning.digital.game.model.gameobjects.StaticObject;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.BindPointPosition;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.model.summons.SummonMode;
import org.lightning.digital.game.model.summons.UnsummonType;
import org.lightning.digital.game.model.team2.group.PlayerFilters.ExcludePlayerFilter;
import org.lightning.digital.game.model.templates.QuestTemplate;
import org.lightning.digital.game.model.templates.flypath.FlyPathEntry;
import org.lightning.digital.game.model.templates.panels.SkillPanel;
import org.lightning.digital.game.model.templates.quest.QuestItems;
import org.lightning.digital.game.model.templates.stats.PlayerStatsTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DELETE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_GATHERABLE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_HEADING_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_KISK_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEVEL_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_NEARBY_QUESTS;
import org.lightning.digital.game.network.aion.serverpackets.SM_NPC_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_PET;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_STANCE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_STATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PRIVATE_STORE;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_REPEAT;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_CANCEL;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_TRANSFORM;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.DuelService;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.SkillLearnService;
import org.lightning.digital.game.services.TownService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.craft.CraftSkillUpdateService;
import org.lightning.digital.game.services.custom.BanditService;
import org.lightning.digital.game.services.custom.NpcLanguageNameService;
import org.lightning.digital.game.services.custom.PlayerStartService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.summons.SummonsService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.model.DispelCategoryType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.Skill.SkillMethod;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.taskmanager.tasks.PlayerMoveTaskManager;
import org.lightning.digital.game.taskmanager.tasks.TeamEffectUpdater;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.lightning.digital.game.world.MapRegion;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;
import org.lightning.digital.game.world.models.InstanceType;
import org.lightning.digital.game.world.models.WorldType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This class is for controlling players.
 * 
 * @author Player
 */
public class PlayerController extends CreatureController<Player> {

	private Logger log = LoggerFactory.getLogger(PlayerController.class);
	private boolean isInShutdownProgress;
	private long lastAttackMilis = 0;
	private long lastAttackedMilis = 0;
	private int stance = 0;

	@Override
	public void see(VisibleObject object) {
		super.see(object);
		if (object instanceof Player) {
			Player player = (Player) object;
			PacketSendUtility.sendPacket(getOwner(), new SM_PLAYER_INFO(player, getOwner().isEnemyFrom(player)));
			
			if (player.isTransformed()) //send sm_transform if player is transformed
				PacketSendUtility.sendPacket(getOwner(), new SM_TRANSFORM(player));
			
			PacketSendUtility.sendPacket(getOwner(), new SM_MOTION(player.getObjectId(), player.getMotions().getActiveMotions()));
			if (player.isInPlayerMode(PlayerMode.RIDE)) {
				PacketSendUtility.sendPacket(getOwner(), new SM_EMOTION(player, EmotionType.RIDE, 0, player.getRide().getNpcId()));
			}
			if (player.getPet() != null) {
				LoggerFactory.getLogger(PlayerController.class).debug(
					"Player " + getOwner().getName() + " sees " + object.getName() + " that has toypet");
				PacketSendUtility.sendPacket(getOwner(), new SM_PET(3, player.getPet()));
			}
			player.getEffectController().sendEffectIconsTo(getOwner());
			if (player.getController().isUnderStance()) {
				PacketSendUtility.sendPacket(getOwner(), new SM_PLAYER_STANCE(player, 1));
			}
		}
		else if (object instanceof Kisk) {
			Kisk kisk = ((Kisk) object);
			PacketSendUtility.sendPacket(getOwner(), new SM_NPC_INFO(kisk, getOwner()));
			if (getOwner().getRace() == kisk.getOwnerRace())
				PacketSendUtility.sendPacket(getOwner(), new SM_KISK_UPDATE(kisk));
		}
		else if (object instanceof Npc) {
			Npc npc = ((Npc) object);
			PacketSendUtility.sendPacket(getOwner(), new SM_NPC_INFO(npc, getOwner()));
			PacketSendUtility.sendPacket(getOwner(), new SM_HEADING_UPDATE(object.getObjectId().intValue(), object.getHeading()));
			
			if (!npc.getEffectController().isEmpty())
				npc.getEffectController().sendEffectIconsTo(getOwner());
			
			if (npc.isPortalEvent()) {
				NpcLanguageNameService.getInstance().renameEventPortal(getOwner(), npc);
			}
			NpcLanguageNameService.getInstance().renameNpc(getOwner(), npc);
			AchievementEngine.getInstance().onAtDistance(new AchievementEnv(object, getOwner(), 0));
			QuestEngine.getInstance().onAtDistance(new QuestEnv(object, getOwner(), 0, 0));
			
		    if (!npc.getEffectController().isEmpty())
		        npc.getEffectController().sendEffectIconsTo(getOwner()); 
			
		}
		else if (object instanceof Summon) {
			Summon npc = ((Summon) object);
			PacketSendUtility.sendPacket(getOwner(), new SM_NPC_INFO(npc, getOwner()));
			if (!npc.getEffectController().isEmpty())
				npc.getEffectController().sendEffectIconsTo(getOwner());
		}
		else if (object instanceof Gatherable || object instanceof StaticObject) {
			PacketSendUtility.sendPacket(getOwner(), new SM_GATHERABLE_INFO(object));
		}
		else if (object instanceof Pet) {
			PacketSendUtility.sendPacket(getOwner(), new SM_PET(3, (Pet) object));
		}
		
		if(getOwner().isSpawned())
			WorldActionService.getInstance().onSeeVisibleObject(getOwner(), object);
	}

	@Override
	public void notSee(VisibleObject object, DeleteType deleteType) {
		super.notSee(object, deleteType);
		if (object instanceof Pet) {
			PacketSendUtility.sendPacket(getOwner(), new SM_PET(4, (Pet) object));
		}
		else {
			PacketSendUtility.sendPacket(getOwner(), new SM_DELETE(object, deleteType));
		}
	}

	public void updateNearbyQuests() {
		HashMap<Integer, Integer> nearbyQuestList = new HashMap<>();

		if(getOwner().getPosition().getMapRegion() == null) { // Prevents exception when method is called before the char is spawned
			return;
		}

		for (int questId : getOwner().getPosition().getMapRegion().getParent().getQuestIds()) {
			// QuestTemplate template = DataManager.QUEST_DATA.getQuestById(questId);
			// if (template.isTimeBased())
			//	continue;
			int diff = 0;
			if (questId <= 0xFFFF)
				diff = QuestService.getLevelRequirementDiff(questId, getOwner().getCommonData().getLevel());
			if (diff <= 2 && QuestService.checkStartConditions(new QuestEnv(null, getOwner(), questId, 0), false)) {
				nearbyQuestList.put(questId, diff);
			}
		}
		PacketSendUtility.sendPacket(getOwner(), new SM_NEARBY_QUESTS(nearbyQuestList));
	}

	public void updateRepeatableQuests() {
		List<Integer> reapeatQuestList = new ArrayList<>();
		for (int questId : getOwner().getPosition().getMapRegion().getParent().getQuestIds()) {
			QuestTemplate template = DataManager.QUEST_DATA.getQuestById(questId);
			if (!template.isTimeBased())
				continue;
			int diff = 0;
			if (questId <= 0xFFFF)
				diff = QuestService.getLevelRequirementDiff(questId, getOwner().getCommonData().getLevel());
			if (diff <= 2 && QuestService.checkStartConditions(new QuestEnv(null, getOwner(), questId, 0), false)) {
				reapeatQuestList.add(questId);
			}
		}
		if (reapeatQuestList.size() > 0)
			PacketSendUtility.sendPacket(getOwner(), new SM_QUEST_REPEAT(reapeatQuestList));
	}

	@Override
	public void onEnterZone(ZoneInstance zone) {
		Player player = getOwner();
		//TODO move?
		if (!zone.canRide() && !InstanceType.isInFFA(getOwner()) && player.isInPlayerMode(PlayerMode.RIDE)) {
			player.unsetPlayerMode(PlayerMode.RIDE);
		}
		WorldService.onEnterZone(player, zone);
		WorldActionService.getInstance().onEnterZone(player, zone);
		BanditService.getInstance().onEnterZone(player, zone);
		if (zone.getAreaTemplate().getZoneName() == null) {
			log.error("No name found for a Zone in the map " + zone.getAreaTemplate().getWorldId());
		}
		else if (!zone.hasQuestZoneHandlers()) {
			AchievementEngine.getInstance().onEnterZone(new AchievementEnv(null, player, 0), zone.getAreaTemplate().getZoneName());
			QuestEngine.getInstance().onEnterZone(new QuestEnv(null, player, 0, 0), zone.getAreaTemplate().getZoneName());
		}
	}

	@Override
	public void onLeaveZone(ZoneInstance zone) {
		Player player = getOwner();
		WorldService.onLeaveZone(player, zone);
		WorldActionService.getInstance().onLeaveZone(player, zone);
		BanditService.getInstance().onLeaveZone(player, zone);
		ZoneName zoneName = zone.getAreaTemplate().getZoneName();
		if (zoneName == null) {
			log.warn("No name for zone template in " + zone.getAreaTemplate().getWorldId());
			return;
		}
		AchievementEngine.getInstance().onLeaveZone(new AchievementEnv(null, player, 0), zoneName);
		QuestEngine.getInstance().onLeaveZone(new QuestEnv(null, player, 0, 0), zoneName);
	}

	public void onEnterWorld() {
		WorldService.onEnterInstance(getOwner());
		WorldActionService.getInstance().onEnterWorld(getOwner());
		AchievementEngine.getInstance().onEnterWorld(new AchievementEnv(null, getOwner(), 0), getOwner().getWorldId());
		QuestEngine.getInstance().onEnterWorld(new QuestEnv(null, getOwner(), 0, 0));
		PrivilegesService.getInstance().onEnterWorld(getOwner());
		BanditService.getInstance().onEnterWorld(getOwner());
		TownService.getInstance().onEnterWorld(getOwner());
		BgService.getInstance().onEnterWorld(getOwner());
		
		if (getOwner().getPosition().getWorldMapInstance().getWorldMap().isExceptBuff()) {
			getOwner().getEffectController().removeAllEffects();
		}
		
		for (Npc flag : getOwner().getPosition().getWorldMapInstance().getFlagObjects()) {
			PacketSendUtility.sendPacket(getOwner(), new SM_NPC_INFO(flag, getOwner()));
		}

		for (Effect ef : getOwner().getEffectController().getAbnormalEffects()) {
			if (ef.isDeityAvatar()) {
				// remove abyss transformation if worldtype != abyss && worldtype != balaurea
				if (getOwner().getWorldType() != WorldType.ABYSS && getOwner().getWorldType() != WorldType.BALAUREA || getOwner().isInInstance() || InstanceType.isInBattleInstance(getOwner())) {
					ef.endEffect();
					getOwner().getEffectController().clearEffect(ef);
				}
			}
			else if (ef.getSkillTemplate().getDispelCategory() == DispelCategoryType.NPC_BUFF) {
				ef.endEffect();
				getOwner().getEffectController().clearEffect(ef);
			}
		}
	}

	public void onLeaveWorld() {
		WorldService.onLeaveWorld(getOwner());
		SerialKillerService.getInstance().onLeaveMap(getOwner());
		WorldActionService.getInstance().onLeaveWorld(getOwner());
		BanditService.getInstance().onLeaveWorld(getOwner());
	}

	public void validateLoginZone() {
		int mapId;
		float x, y, z;
		byte h;
		boolean moveToBind = false;

		BindPointPosition bind = getOwner().getBindPoint();

		if (bind != null) {
			mapId = bind.getMapId();
			x = bind.getX();
			y = bind.getY();
			z = bind.getZ();
			h = bind.getHeading();
		}
		else {
			PlayerInitialData.LocationData start = DataManager.PLAYER_INITIAL_DATA.getSpawnLocation(getOwner().getRace());

			mapId = start.getMapId();
			x = start.getX();
			y = start.getY();
			z = start.getZ();
			h = start.getHeading();
		}
		if (!SiegeService.getInstance().validateLoginZone(getOwner())) {
			moveToBind = true;
		}
		else {
			long lastOnline = getOwner().getCommonData().getLastOnline().getTime();
			long secondsOffline = (System.currentTimeMillis() / 1000) - lastOnline / 1000;
			if (secondsOffline > 10 * 60) { // Logout in no-recall zone sends you to bindpoint after 10 (??) minutes
				for (ZoneInstance zone : getOwner().getPosition().getMapRegion().getZones(getOwner())) {
					if (!zone.canRecall()) {
					//	moveToBind = true; //Temporary fix untill zones will be reparsed with right Rcall perameter
						break;
					}
				}
			}
		}

		if (moveToBind)
			World.getInstance().setPosition(getOwner(), mapId, x, y, z, h);
	}

	public void onDie(@Nonnull Creature lastAttacker, boolean showPacket) {
		Player player = this.getOwner();
		player.getController().cancelCurrentSkill();
		player.setRebirthRevive(getOwner().haveSelfRezEffect());
		showPacket = player.hasResurrectBase() ? false : showPacket;
		Creature master = lastAttacker.getMaster();

		BanditService.getInstance().onDie(player);
		
		// High ranked kill announce
		
		if (player.getAbyssRank() != null && player.getAbyssRank().getRank().getId() >= 14) {
			if (player.getWorldId() == 210050000 || player.getWorldId() == 220070000 || player.getWorldId() == 400010000 ||
					player.getWorldId() == 600010000 || player.getWorldId() == 600070000) {
				World.getInstance().doOnAllPlayers((Player) -> {
					if (Player != player && player.getWorldType() == Player.getWorldType() && !Player.isInInstance()) {
						PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_ABYSS_ORDER_RANKER_DIE(player, AbyssRankEnum.getRankDescriptionId(player)));
					}
				});
			}
		}

		if (DuelService.getInstance().isDueling(player.getObjectId())) {
			if (master != null && DuelService.getInstance().isDueling(player.getObjectId(), master.getObjectId())) {
				DuelService.getInstance().loseDuel(player);
				player.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
				player.getLifeStats().setCurrentHpPercent(33);
				player.getLifeStats().setCurrentMpPercent(33);
				return;
			}
			DuelService.getInstance().loseDuel(player);
		}

		/**
		 * Release summon
		 */
		Summon summon = player.getSummon();
		if (summon != null) {
			SummonsService.doMode(SummonMode.RELEASE, summon, UnsummonType.UNSPECIFIED);
		}

		// setIsFlyingBeforeDead for PlayerReviveService
		if (player.isInState(CreatureState.FLYING)) {
			player.setIsFlyingBeforeDeath(true);
		}

		// ride
		player.setPlayerMode(PlayerMode.RIDE, null);
		player.unsetState(CreatureState.RESTING);
		player.unsetState(CreatureState.FLOATING_CORPSE);

		// unsetflying
		player.unsetState(CreatureState.FLYING);
		player.unsetState(CreatureState.GLIDING);
		player.unsetFlyState(FlyState.FLYING);
		player.unsetFlyState(FlyState.GLIDING);
		
		if (player.getController().isUnderStance())
			player.getController().stopStance();

		if (WorldActionService.getInstance().onDie(player, lastAttacker)) {
			super.onDie(lastAttacker);
			return;
		}
		
		WorldService.onDie(player, lastAttacker);
		
		//AchievementEngine
		if (player.getPosition() != null) {
			List<ZoneInstance> zones = player.getPosition().getMapRegion().getZones(player);
			for (ZoneInstance zone : zones) {
				AchievementEngine.getInstance().onDieInZone(new AchievementEnv(lastAttacker, player, 0), zone.getAreaTemplate().getZoneName().name());
			}
		}
		AchievementEngine.getInstance().onDie(new AchievementEnv(null, player, 0));

		MapRegion mapRegion = player.getPosition().getMapRegion();
		if (mapRegion != null && mapRegion.onDie(lastAttacker, getOwner())) {
			return;
		}

		this.doReward();

		if (master instanceof Npc || master == player) {
			if (player.getLevel() > 4 && !isNoDeathPenaltyInEffect())
				player.getCommonData().calculateExpLoss();
		}

		// Effects removed with super.onDie()
		super.onDie(lastAttacker);

		// send sm_emotion with DIE
		// have to be send after state is updated!
		sendDieFromCreature(lastAttacker, showPacket);

		QuestEngine.getInstance().onDie(new QuestEnv(null, player, 0, 0));

		if (player.isInGroup2()) {
			player.getPlayerGroup2().sendPacket(SM_SYSTEM_MESSAGE.STR_MSG_COMBAT_FRIENDLY_DEATH(player.getName()),
				new ExcludePlayerFilter(player));
		}
	}

	@Override
	public void onDie(@Nonnull Creature lastAttacker) {
		this.onDie(lastAttacker, true);
	}

	public void sendDie() {
		sendDieFromCreature(getOwner(), true);
	}

	private void sendDieFromCreature(@Nonnull Creature lastAttacker, boolean showPacket) {
		Player player = this.getOwner();

		PacketSendUtility.broadcastPacket(player,
			new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		if (showPacket) {
			int kiskTimeRemaining = (player.getKisk() != null ? player.getKisk().getRemainingLifetime() : 0);
			if (player.getSKInfo().getRank() > 1)
				kiskTimeRemaining = 0;
			PacketSendUtility.sendPacket(player, new SM_DIE(player.canUseRebirthRevive(), player.haveSelfRezItem(), kiskTimeRemaining, 0,
				isInvader(player)));
		}

		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_COMBAT_MY_DEATH);
	}

	private boolean isInvader(Player player) {
		if (player.getRace().equals(Race.ASMODIANS)) {
			return player.getWorldId() == 210060000;
		}
		else {
			return player.getWorldId() == 220050000;
		}
	}

	@Override
	public void doReward() {
		PvpService.getInstance().doReward(getOwner());
	}

	@Override
	public void onBeforeSpawn() {
		super.onBeforeSpawn();
		if (getOwner().getIsFlyingBeforeDeath())
			getOwner().unsetState(CreatureState.FLOATING_CORPSE);
		else
			getOwner().unsetState(CreatureState.DEAD);
		getOwner().setState(CreatureState.ACTIVE);
	}

	@Override
	public void attackTarget(Creature target, int time) {
		if (!RestrictionsManager.canAttack(getOwner(), target))
			return;

		/*// Normal attack is already limited client side (ex. Press C and attacker approaches target)
		// but need a check server side too also for Z axis issue

		if (!MathUtil.isInAttackRange(getOwner(), target, getOwner().getGameStats().getAttackRange().getCurrent() / 1000f + 1))
			return;*/

		if (!GeoEngine.getInstance().canSee(getOwner(), target)) {
			PacketSendUtility.sendPacket(getOwner(), SM_SYSTEM_MESSAGE.STR_ATTACK_OBSTACLE_EXIST);
			return;
		}

		if (target instanceof Npc) {
			AchievementEngine.getInstance().onAttack(new AchievementEnv(target, getOwner(), 0));
			QuestEngine.getInstance().onAttack(new QuestEnv(target, getOwner(), 0, 0));
		}

		/*int attackSpeed = gameStats.getAttackSpeed().getCurrent();

		long milis = System.currentTimeMillis();
		// network ping..
		if (milis - lastAttackMilis + 300 < attackSpeed) {
			// hack
			return;
		}
		lastAttackMilis = milis;*/

		/**
		 * notify attack observers
		 */
		super.attackTarget(target, time);

	}

	@Override
	public void onAttack(Creature creature, int skillId, TYPE type, int damage, boolean notifyAttack, LOG logId, AttackStatus attackStatus) {
		if (getOwner().getLifeStats().isAlreadyDead())
			return;

		if (getOwner().isInvul() || getOwner().isProtectionActive())
			damage = 0;

		cancelUseItem();
		cancelGathering();
		super.onAttack(creature, skillId, type, damage, notifyAttack, logId, attackStatus);

		if (creature instanceof Npc) {
			QuestEngine.getInstance().onAttack(new QuestEnv(creature, getOwner(), 0, 0));
			//AchievementEngine
			AchievementEngine.getInstance().onAttack(new AchievementEnv(creature, getOwner(), 0));
		}

		lastAttackedMilis = System.currentTimeMillis();
	}

	public void useSkill(int skillId, int targetType, float x, float y, float z, int time) {
		Player player = getOwner();

		Skill skill = SkillEngine.getInstance().getSkillFor(player, skillId, player.getTarget());

		if (skill != null) {
			if (!RestrictionsManager.canUseSkill(player, skill))
				return;
			if (player.getTarget() instanceof Npc && WorldActionService.getInstance().canUseHealEffect((Npc) player.getTarget(), skill))
				return;

			skill.setTargetType(targetType, x, y, z);
			skill.setHitTime(time);
			skill.useSkill();
		}
	}

	public void useSkill(SkillTemplate template, int targetType, float x, float y, float z, int clientHitTime, int skillLevel) {
		Player player = getOwner();
		Skill skill = null;
		skill = SkillEngine.getInstance().getSkillFor(player, template, player.getTarget());
		if (skill == null && player.isTransformed()) {
			SkillPanel panel = DataManager.PANEL_SKILL_DATA.getSkillPanel(player.getTransformModel().getPanelId());
			if (panel != null && panel.canUseSkill(template.getSkillId(), skillLevel)) {
				skill = SkillEngine.getInstance().getSkillFor(player, template, player.getTarget(), skillLevel);
			}
		}

		if (skill != null) {
			if (!RestrictionsManager.canUseSkill(player, skill)) {
				return;
			}
			if (player.getTarget() instanceof Npc && WorldActionService.getInstance().canUseHealEffect((Npc) player.getTarget(), skill)) {
				return;
			}
			skill.setTargetType(targetType, x, y, z);
			skill.setHitTime(clientHitTime);
			skill.useSkill();
		}
	}

	@Override
	public void onMove() {
		getOwner().getObserveController().notifyMoveObservers();
		super.onMove();
	}

	@Override
	public void onStopMove() {
		PlayerMoveTaskManager.getInstance().removePlayer(getOwner());
		getOwner().getObserveController().notifyMoveObservers();
		getOwner().getMoveController().setInMove(false);
		updateZone();
		if (!getOwner().isStumbleBug())
			cancelCurrentSkill();
		else 
			getOwner().setStumbleBug(false);
		super.onStopMove();
	}

	@Override
	public void onStartMove() {
		super.onStartMove();
		getOwner().getMoveController().setInMove(true);
		PlayerMoveTaskManager.getInstance().addPlayer(getOwner());
		cancelUseItem();
		cancelCurrentSkill();
	}

	@Override
	public void cancelCurrentSkill() {
		if (getOwner().getCastingSkill() == null) {
			return;
		}

		Player player = getOwner();
		Skill castingSkill = player.getCastingSkill();
		castingSkill.cancelCast();
		player.removeSkillCoolDown(castingSkill.getSkillTemplate().getCooldownId());
		player.setCasting(null);
		castingSkill.cancellStartSkillTask();
		player.setNextSkillUse(0);
		if (castingSkill.getSkillMethod() == SkillMethod.CAST || castingSkill.getSkillMethod() == SkillMethod.CHARGE) {
			PacketSendUtility.broadcastPacket(player, new SM_SKILL_CANCEL(player, castingSkill.getSkillTemplate().getSkillId()), true);
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_SKILL_CANCELED);
		}
		else if (castingSkill.getSkillMethod() == SkillMethod.ITEM) {
			PacketSendUtility.sendPacket(player,
				SM_SYSTEM_MESSAGE.STR_ITEM_CANCELED(new DescriptionId(castingSkill.getItemTemplate().getNameId())));
			player.removeItemCoolDown(castingSkill.getItemTemplate().getUseLimits().getDelayId());
			PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), castingSkill.getFirstTarget()
				.getObjectId(), castingSkill.getItemObjectId(), castingSkill.getItemTemplate().getTemplateId(), 0, 3, 0), true);
		}
	}

	@Override
	public void cancelUseItem() {
		Player player = getOwner();
		Item usingItem = player.getUsingItem();
		player.setUsingItem(null);
		if (hasTask(TaskId.ITEM_USE)) {
			cancelTask(TaskId.ITEM_USE);
			PacketSendUtility.broadcastPacket(player,
				new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), usingItem == null ? 0 : usingItem.getObjectId(), usingItem == null ? 0
					: usingItem.getItemTemplate().getTemplateId(), 0, 3, 0), true);
		}
	}

	public void cancelGathering() {
		Player player = getOwner();
		if (player.getTarget() instanceof Gatherable) {
			Gatherable g = (Gatherable) player.getTarget();
			g.getController().finishGathering(player);
		}
	}

	public void updatePassiveStats() {
		Player player = getOwner();
		for (PlayerSkillEntry skillEntry : player.getSkillList().getAllSkills()) {
			Skill skill = SkillEngine.getInstance().getSkillFor(player, skillEntry.getSkillId(), player.getTarget());
			if (skill != null && skill.isPassive()) {
				SkillEngine.getInstance().applyEffectDirectly(skill.getSkillId(), player, player, 0);
			}
		}
	}

	@Override
	public Player getOwner() {
		return (Player) super.getOwner();
	}

	public boolean isDueling(Player player) {
		return DuelService.getInstance().isDueling(player.getObjectId(), getOwner().getObjectId());
	}

	public boolean isInShutdownProgress() {
		return isInShutdownProgress;
	}

	public void setInShutdownProgress(boolean isInShutdownProgress) {
		this.isInShutdownProgress = isInShutdownProgress;
	}

	@Override
	public void onDialogSelect(int dialogId, int prevDialogId, Player player, int questId, int extendedRewardIndex) {
		switch (dialogId) {
			case 2:
				PacketSendUtility.sendPacket(player, new SM_PRIVATE_STORE(getOwner().getStore(), player));
				break;
		}
	}

	public void upgradePlayer() {
		Player player = getOwner();
		byte level = player.getLevel();

		PlayerStatsTemplate statsTemplate = DataManager.PLAYER_STATS_DATA.getTemplate(player);
		player.setPlayerStatsTemplate(statsTemplate);

		player.getLifeStats().synchronizeWithMaxStats();
		player.getLifeStats().updateCurrentStats();

		PacketSendUtility.broadcastPacket(player, new SM_LEVEL_UPDATE(player.getObjectId(), 0, level), true);

		PlayerStartService.getInstance().onUpdate(player);
		
		AchievementEngine.getInstance().onLvlUp(new AchievementEnv(null, player, 0));

		QuestEngine.getInstance().onLvlUp(new QuestEnv(null, player, 0, 0));
		updateNearbyQuests();

		// add new skills
		SkillLearnService.addNewSkills(player);

		player.getController().updatePassiveStats();

		// add recipe for morph
		if (player.getCommonData().isDaeva())
			CraftSkillUpdateService.getInstance().setMorphRecipe(player);

		if (player.isInTeam()) {
			TeamEffectUpdater.getInstance().startTask(player);
		}
		if (player.isLegionMember())
			LegionService.getInstance().updateMemberInfo(player);
		player.getNpcFactions().onLevelUp();
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
	}

	/**
	 * After entering game player char is "blinking" which means that it's in under some protection, after making an
	 * action char stops blinking. - Starts protection active - Schedules task to end protection
	 */
	public void startProtectionActiveTask() {
		if (!getOwner().isProtectionActive()) {
			getOwner().setVisualState(CreatureVisualState.BLINKING);
			AttackUtil.cancelCastOn((Creature) getOwner());
			AttackUtil.removeTargetFrom((Creature) getOwner());
			PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()), true);
			Future<?> task = ThreadPoolManager.getInstance().schedule(() -> { stopProtectionActiveTask(); }, 60000);
			addTask(TaskId.PROTECTION_ACTIVE, task);
		}
	}

	/**
	 * Stops protection active task after first move or use skill
	 */
	public void stopProtectionActiveTask() {
		cancelTask(TaskId.PROTECTION_ACTIVE);
		Player player = getOwner();
		if (player != null && player.isSpawned()) {
			player.unsetVisualState(CreatureVisualState.BLINKING);
			PacketSendUtility.broadcastPacket(player, new SM_PLAYER_STATE(player), true);
			notifyAIOnMove();
		}
	}

	/**
	 * When player arrives at destination point of flying teleport
	 */
	public void onFlyTeleportEnd() {
		Player player = getOwner();
		if (player.isInPlayerMode(PlayerMode.WINDSTREAM)) {
			player.unsetPlayerMode(PlayerMode.WINDSTREAM);
			player.getLifeStats().triggerFpReduce();
			player.unsetState(CreatureState.FLYING);
			player.unsetFlyState(FlyState.FLYING);
			player.setFlyState(FlyState.GLIDING);
			player.setState(CreatureState.ACTIVE);
			player.setState(CreatureState.GLIDING);
			player.getGameStats().updateStatsAndSpeedVisually();
		}
		else {
			player.unsetState(CreatureState.FLIGHT_TELEPORT);
			player.setFlightTeleportId(0);

			if (SecurityConfig.ENABLE_FLYPATH_VALIDATOR) {
				long diff = (System.currentTimeMillis() - player.getFlyStartTime());
				FlyPathEntry path = player.getCurrentFlyPath();

				if (player.getWorldId() != path.getEndWorldId()) {
					AuditLogger.info(player, "Player tried to use flyPath #" + path.getId() + " from not native start world " + player.getWorldId()
						+ ". expected " + path.getEndWorldId());
				}

				if (diff < path.getTimeInMs()) {
					AuditLogger.info(player, "Player " + player.getName() + " used flypath bug " + diff + " instead of " + path.getTimeInMs());
					/*
					 * todo if works teleport player to start_* xyz, or even ban
					 */
				}

				player.setCurrentFlypath(null);
			}

			player.setFlightDistance(0);
			player.setState(CreatureState.ACTIVE);
			updateZone();
		}
	}

	public boolean addItems(int itemId, int count) {
		return ItemService.addQuestItems(getOwner(), Collections.singletonList(new QuestItems(itemId, count)));
	}

	public void startStance(int skillId) {
		stance = skillId;
		if (skillId != 0) {
			PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STANCE(getOwner(), 1), true);
			getOwner().getObserveController().addObserver(new ActionObserver(ObserverType.ABNORMALSETTED) {
				@Override
				public void abnormalsetted(AbnormalState state) {
					if ((state.getId() & AbnormalState.STANCE_OFF.getId()) != 0) {
						stopStance();
					}
				}
			});
		}
		else {
			PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STANCE(getOwner(), 0), true);
		}
	}
	
	public void stopStance() {
		getOwner().getEffectController().removeNoshowEffect(stance);
		getOwner().getEffectController().removeEffect(stance);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STANCE(getOwner(), 0), true);
		stance = 0;
	}
	
	public int getStanceSkillId() {
		return stance;
	}

	public boolean isUnderStance() {
		return stance != 0;
	}

	public void updateSoulSickness(int skillId) {
		Player player = getOwner();
		House house = player.getActiveHouse();
		if (house != null)
			switch (house.getHouseType()) {
				case MANSION:
				case ESTATE:
				case PALACE:
					return;
				default:
					break;
			}
	}

	/**
	 * Player is considered in combat if he's been attacked or has attacked less or equal 10s before
	 * 
	 * @return true if the player is actively in combat
	 */
	public boolean isInCombat() {
		return (((System.currentTimeMillis() - lastAttackedMilis) <= 10000) || ((System.currentTimeMillis() - lastAttackMilis) <= 10000));
	}

	/**
	 * Check if NoDeathPenalty is active
	 * 
	 * @param player
	 * @return boolean
	 */
	public boolean isNoDeathPenaltyInEffect() {
		// Check if NoDeathPenalty is active
		Iterator<Effect> iterator = getOwner().getEffectController().iterator();
		while (iterator.hasNext()) {
			Effect effect = iterator.next();
			if (effect.isNoDeathPenalty())
				return true;
		}
		return false;
	}

	/**
	 * Check if NoResurrectPenalty is active
	 * 
	 * @param player
	 * @return boolean
	 */
	public boolean isNoResurrectPenaltyInEffect() {
		// Check if NoResurrectPenalty is active
		Iterator<Effect> iterator = getOwner().getEffectController().iterator();
		while (iterator.hasNext()) {
			Effect effect = iterator.next();
			if (effect.isNoResurrectPenalty())
				return true;
		}
		return false;
	}

	/**
	 * Check if HiPass is active
	 * 
	 * @param player
	 * @return boolean
	 */
	public boolean isHiPassInEffect() {
		// Check if HiPass is active
		Iterator<Effect> iterator = getOwner().getEffectController().iterator();
		while (iterator.hasNext()) {
			Effect effect = iterator.next();
			if (effect.isHiPass())
				return true;
		}
		return false;
	}

	public static boolean isAbnormalCheck(Player player, int effectId) {
		return player.getEffectController().hasAbnormalEffect(effectId);
	}
}
