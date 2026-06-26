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
package org.lightning.digital.game.model.gameobjects;

import java.util.Iterator;

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.configs.main.AIConfig;
import org.lightning.digital.game.controllers.NpcController;
import org.lightning.digital.game.controllers.movement.NpcMoveController;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AI2Engine;
import org.lightning.digital.game.engines.ai.AITemplate;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.spawn.models.WalkerGroup;
import org.lightning.digital.game.engines.spawn.models.WalkerGroupShift;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.skill.NpcSkillList;
import org.lightning.digital.game.model.stats.container.NpcGameStats;
import org.lightning.digital.game.model.stats.container.NpcLifeStats;
import org.lightning.digital.game.model.templates.item.ItemAttackType;
import org.lightning.digital.game.model.templates.npc.AbyssNpcType;
import org.lightning.digital.game.model.templates.npc.GroupDropType;
import org.lightning.digital.game.model.templates.npc.NpcRank;
import org.lightning.digital.game.model.templates.npc.NpcRating;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.npc.NpcTemplateType;
import org.lightning.digital.game.model.templates.npcshout.NpcShout;
import org.lightning.digital.game.model.templates.npcshout.ShoutEventType;
import org.lightning.digital.game.model.templates.npcshout.ShoutType;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_LOOKATOBJECT;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.TribeRelationService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldPosition;
import org.lightning.digital.game.world.models.WorldType;

import com.google.common.base.Preconditions;

/**
 * This class is a base class for all in-game NPCs, what includes: monsters and
 * npcs that player can talk to (aka Citizens)
 * 
 * @author Luno
 */
public class Npc extends Creature {

	private WalkerGroup walkerGroup;
	private boolean isQuestBusy = false;
	private NpcSkillList skillList;
	private WalkerGroupShift walkerGroupShift;
	private long lastShoutedSeconds;
	private String masterName = StringUtils.EMPTY;
	private int creatorId = 0;
	private int townId;
	private ItemAttackType attacktype = ItemAttackType.PHYSICAL;
	private int aRange = getObjectTemplate().getAggroRange();
	private boolean portalEvent = false;
	private String portalEventName;
	private CustomEvent portalEventTemplate = null;
	private byte npcLevel = 0;
	private Race npcRace;
	private int titleId = 0;

	public Npc(int objId, NpcController controller, SpawnTemplate spawnTemplate, NpcTemplate objectTemplate) {
		this(objId, controller, spawnTemplate, objectTemplate, objectTemplate.getLevel());
	}

	public Npc(int objId, NpcController controller, SpawnTemplate spawnTemplate, NpcTemplate objectTemplate,
			byte level) {
		super(objId, controller, spawnTemplate, objectTemplate, new WorldPosition(spawnTemplate.getWorldId()));
		Preconditions.checkNotNull(objectTemplate, "Npcs should be based on template");
		controller.setOwner(this);
		moveController = new NpcMoveController(this);
		skillList = new NpcSkillList(this);
		setupStatContainers(level);

		boolean aiOverride = false;
		if (spawnTemplate.getModel() != null) {
			if (spawnTemplate.getModel().getAi() != null) {
				aiOverride = true;
				AI2Engine.getInstance().setupAI(spawnTemplate.getModel().getAi(), this);
			}
		}

		if (!aiOverride)
			AI2Engine.getInstance().setupAI(objectTemplate.getAi(), this);

		lastShoutedSeconds = System.currentTimeMillis() / 1000;
	}

	@Override
	public NpcMoveController getMoveController() {
		return (NpcMoveController) super.getMoveController();
	}

	/**
	 * @param level
	 */
	protected void setupStatContainers(byte level) {
		setGameStats(new NpcGameStats(this));
		setLifeStats(new NpcLifeStats(this));
	}

	@Override
	public NpcTemplate getObjectTemplate() {
		return (NpcTemplate) objectTemplate;
	}

	@Override
	public String getName() {
		return getObjectTemplate().getName();
	}

	public int getNpcId() {
		return getObjectTemplate().getTemplateId();
	}

	@Override
	public byte getLevel() {
		if (WorldActionService.getInstance().getNpcLevel(this) != 0 && this.npcLevel == 0)
			return WorldActionService.getInstance().getNpcLevel(this);
		if (this.npcLevel != 0 && WorldActionService.getInstance().getNpcLevel(this) == 0)
			return npcLevel;
		else
			return getObjectTemplate().getLevel();
	}

	public AbyssNpcType getAbyssNpcType() {
		return getObjectTemplate().getAbyssNpcType();
	}

	public NpcRating getRating() {
		return getObjectTemplate().getRating();
	}

	public NpcRank getRank() {
		return getObjectTemplate().getRank();
	}

	public NpcTemplateType getNpcTemplateType() {
		return getObjectTemplate().getNpcTemplateType();
	}

	public int getHpGauge() {
		return getObjectTemplate().getHpGauge();
	}

	@Override
	public NpcLifeStats getLifeStats() {
		return (NpcLifeStats) super.getLifeStats();
	}

	@Override
	public NpcGameStats getGameStats() {
		return (NpcGameStats) super.getGameStats();
	}

	@Override
	public NpcController getController() {
		return (NpcController) super.getController();
	}

	@Override
	public ItemAttackType getAttackType() {
		return ai2.modifyAttackType(attacktype);
	}

	public NpcSkillList getSkillList() {
		return this.skillList;
	}

	public void setNpcSkillList(NpcSkillList skillList) {
		this.skillList = skillList;
	}

	public boolean hasWalkRoutes() {
		return getSpawn().getWalkerId() != null || (getSpawn().hasRandomWalk() && AIConfig.ACTIVE_NPC_MOVEMENT);
	}

	@Override
	public TribeClass getTribe() {
		TribeClass transformTribe = getTransformModel().getTribe();
		if (transformTribe != null) {
			return transformTribe;
		}
		return this.getObjectTemplate().getTribe();
	}

	@Override
	public TribeClass getBaseTribe() {
		return DataManager.TRIBE_RELATIONS_DATA.getBaseTribe(getTribe());
	}

	public int getAggroRange() {
		return ai2.modifyARange(aRange);
	}

	/**
	 * Check whether npc located near initial spawn location
	 * 
	 * @return true or false
	 */
	public boolean isAtSpawnLocation() {
		return getDistanceToSpawnLocation() < 3;
	}

	@Override
	public boolean isEnemy(Creature creature) {
		return creature.isEnemyFrom(this) || this.isEnemyFrom(creature);
	}

	@Override
	public boolean isEnemyFrom(Creature creature) {
		return TribeRelationService.isAggressive(creature, this) || TribeRelationService.isHostile(creature, this);
	}

	@Override
	public boolean isEnemyFrom(Npc npc) {
		return TribeRelationService.isAggressive(this, npc) || TribeRelationService.isHostile(this, npc);
	}

	@Override
	public boolean isEnemyFrom(Player player) {
		return player.isEnemyFrom(this) || type == CreatureType.AGGRESSIVE.getId()
				|| type == CreatureType.ATTACKABLE.getId();
	}

	@Override
	public int getType(Creature creature) {
		int typeForPlayer = -1;
		if (TribeRelationService.isNone(this, creature))
			typeForPlayer = CreatureType.PEACE.getId();
		else if (TribeRelationService.isAggressive(this, creature))
			typeForPlayer = CreatureType.AGGRESSIVE.getId();
		else if (TribeRelationService.isHostile(this, creature))
			typeForPlayer = CreatureType.ATTACKABLE.getId();
		else if (TribeRelationService.isFriend(this, creature) || TribeRelationService.isNeutral(this, creature))
			typeForPlayer = CreatureType.FRIEND.getId();
		else if (TribeRelationService.isSupport(this, creature))
			typeForPlayer = CreatureType.SUPPORT.getId();
		return typeForPlayer;
	}

	/**
	 * @return distance to spawn location
	 */
	public double getDistanceToSpawnLocation() {
		return MathUtil.getDistance(getSpawn().getX(), getSpawn().getY(), getSpawn().getZ(), getX(), getY(), getZ());
	}

	@Override
	public int getSeeState() {
		int skillSeeState = super.getSeeState();
		int congenitalSeeState = getObjectTemplate().getRating().getCongenitalSeeState().getId();
		return Math.max(skillSeeState, congenitalSeeState);
	}

	public boolean getIsQuestBusy() {
		return isQuestBusy;
	}

	public void setIsQuestBusy(boolean busy) {
		isQuestBusy = busy;
	}

	/**
	 * @return Name of the Master
	 */
	public String getMasterName() {
		return masterName;
	}

	public void setMasterName(String masterName) {
		this.masterName = masterName;
	}

	/**
	 * @return UniqueId of the VisibleObject which created this Npc (could be player
	 *         or house)
	 */
	public int getCreatorId() {
		return creatorId;
	}

	public void setCreatorId(int creatorId) {
		this.creatorId = creatorId;
	}

	public int getTownId() {
		return townId;
	}

	public void setTownId(int townId) {
		this.townId = townId;
	}

	public VisibleObject getCreator() {
		return null;
	}

	@Override
	public void setTarget(VisibleObject creature) {
		if (getTarget() != creature) {
			super.setTarget(creature);
			super.clearAttackedCount();
			getGameStats().renewLastChangeTargetTime();
			if (!getLifeStats().isAlreadyDead()) {
				PacketSendUtility.broadcastPacket(this, new SM_LOOKATOBJECT(this));
			}
		}
	}

	public void setWalkerGroup(WalkerGroup wg) {
		this.walkerGroup = wg;
	}

	public WalkerGroup getWalkerGroup() {
		return walkerGroup;
	}

	public void setWalkerGroupShift(WalkerGroupShift shift) {
		this.walkerGroupShift = shift;
	}

	public WalkerGroupShift getWalkerGroupShift() {
		return walkerGroupShift;
	}

	@Override
	public boolean isFlag() {
		return getObjectTemplate().getNpcTemplateType().equals(NpcTemplateType.FLAG);
	}

	@Override
	public boolean isRaidMonster() {
		return getObjectTemplate().getNpcTemplateType().equals(NpcTemplateType.RAID_MONSTER);
	}

	public boolean isBoss() {
		return getObjectTemplate().getRating() == NpcRating.HERO
				|| getObjectTemplate().getRating() == NpcRating.LEGENDARY;
	}

	public boolean hasStatic() {
		return getSpawn().getStaticId() != 0;
	}

	public NpcDrop getNpcDrop() {
		return getObjectTemplate().getNpcDrop();
	}

	public void setNpcType(int newType) {
		type = newType;
	}

	public boolean isRewardAP() {
		if (this instanceof SiegeNpc) {
			return true;
		} else if (this.getWorldType() == WorldType.ABYSS) {
			return true;
		} else if (this.getAi2().ask(AIQuestion.SHOULD_REWARD_AP).isPositive()) {
			return true;
		} else if (this.getWorldType() == WorldType.BALAUREA) {
			return getRace() == Race.DRAKAN || getRace() == Race.LIZARDMAN;
		}

		return false;
	}

	public boolean canBuyFrom() {
		return DataManager.TRADE_LIST_DATA.getTradeListTemplate(this.getNpcId()) != null
				&& getObjectTemplate().hasBuyList();
	}

	public boolean canSellTo() {
		return DataManager.TRADE_LIST_DATA.getTradeListTemplate(this.getNpcId()) != null
				&& getObjectTemplate().hasSellList();
	}

	public boolean canTradeIn() {
		return DataManager.TRADE_LIST_DATA.getTradeInListTemplate(this.getNpcId()) != null
				&& getObjectTemplate().hasTradeInList();
	}

	public boolean canPurchase() {
		return DataManager.TRADE_LIST_DATA.getPurchaseTemplate(this.getNpcId()) != null
				&& getObjectTemplate().hasPurchaseList();
	}

	public boolean mayShout(int delaySeconds) {
		if (!DataManager.NPC_SHOUT_DATA.hasAnyShout(getPosition().getMapId(), getNpcId()))
			return false;
		return (System.currentTimeMillis() - lastShoutedSeconds) / 1000 >= delaySeconds;
	}

	public GroupDropType getGroupDrop() {
		return getObjectTemplate().getGroupDrop();
	}

	public void shout(final NpcShout shout, final Creature target, final Object param, int delaySeconds) {
		if (shout.getWhen() != ShoutEventType.DIED && shout.getWhen() != ShoutEventType.BEFORE_DESPAWN
				&& getLifeStats().isAlreadyDead() || !mayShout(delaySeconds))
			return;

		if (shout.getPattern() != null
				&& !((AITemplate) getAi2()).onPatternShout(shout.getWhen(), shout.getPattern(), shout.getSkillNo()))
			return;

		final int shoutRange = getObjectTemplate().getMinimumShoutRange();
		if (shout.getShoutType() == ShoutType.SAY && !(target instanceof Player)
				|| target != null && !MathUtil.isIn3dRange(target, this, shoutRange))
			return;

		final Npc thisNpc = this;
		final SM_SYSTEM_MESSAGE message = new SM_SYSTEM_MESSAGE(true, shout.getStringId(), getObjectId(), 1, param);
		lastShoutedSeconds = System.currentTimeMillis() / 1000;

		ThreadPoolManager.getInstance().schedule(() -> {
			if (thisNpc.getLifeStats().isAlreadyDead() && shout.getWhen() != ShoutEventType.DIED
					&& shout.getWhen() != ShoutEventType.BEFORE_DESPAWN)
				return;

			// message for the specific player (when IDLE we are already broadcasting!!!)
			if (shout.getShoutType() == ShoutType.SAY || shout.getWhen() == ShoutEventType.IDLE) {
				// [RR] Should we have lastShoutedSeconds separated from broadcasts (??)
				PacketSendUtility.sendPacket((Player) target, message);
			} else {
				Iterator<Player> iter = thisNpc.getKnownList().getKnownPlayers().values().iterator();
				while (iter.hasNext()) {
					Player kObj = iter.next();
					if (kObj.getLifeStats().isAlreadyDead() || !kObj.isOnline())
						continue;
					if (MathUtil.isIn3dRange(kObj, thisNpc, shoutRange))
						PacketSendUtility.sendPacket(kObj, message);
				}
			}
		}, delaySeconds * 1000);
	}

	public int getMasterMagicBoost() {
		return 0;
	}

	/**
	 * @return the portalEvent
	 */
	public boolean isPortalEvent() {
		return portalEvent;
	}

	/**
	 * @param portalEvent the portalEvent to set
	 */
	public void setPortalEvent(boolean portalEvent) {
		this.portalEvent = portalEvent;
	}

	/**
	 * @return the portalEventName
	 */
	public String getPortalEventName() {
		return portalEventName;
	}

	/**
	 * @param portalEventName the portalEventName to set
	 */
	public void setPortalEventName(String portalEventName) {
		this.portalEventName = portalEventName;
	}

	/**
	 * @return the portalEventTemplate
	 */
	public CustomEvent getPortalEventTemplate() {
		return portalEventTemplate;
	}

	/**
	 * @param portalEventTemplate the portalEventTemplate to set
	 */
	public void setPortalEventTemplate(CustomEvent portalEventTemplate) {
		this.portalEventTemplate = portalEventTemplate;
	}

	public void setLevel(byte value) {
		getObjectTemplate().setLevel(value);
	}

	@Override
	public Race getRace() {
		if (this.npcRace != null)
			return npcRace;
		return this.getObjectTemplate().getRace();
	}

	public void setRace(Race value) {
		this.getObjectTemplate().setRace(value);
	}

	public int getTitleId() {
		if (this.titleId != 0)
			return titleId;
		return getObjectTemplate().getTitleId();
	}

	public void setTitleId(int value) {
		this.getObjectTemplate().setTitleId(value);
	}
}
