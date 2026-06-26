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
package org.lightning.digital.game.engines.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.AIConfig;
import org.lightning.digital.game.controllers.attack.AggroList;
import org.lightning.digital.game.controllers.effect.EffectController;
import org.lightning.digital.game.controllers.movement.NpcMoveController;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.event.AIListenable;
import org.lightning.digital.game.engines.ai.handler.ActivateEventHandler;
import org.lightning.digital.game.engines.ai.handler.AttackEventHandler;
import org.lightning.digital.game.engines.ai.handler.CreatureEventHandler;
import org.lightning.digital.game.engines.ai.handler.DiedEventHandler;
import org.lightning.digital.game.engines.ai.handler.MoveEventHandler;
import org.lightning.digital.game.engines.ai.handler.ShoutEventHandler;
import org.lightning.digital.game.engines.ai.handler.SpawnEventHandler;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.ai.models.AISubState;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.ai.poll.NpcAIPolls;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.skill.NpcSkillList;
import org.lightning.digital.game.model.stats.container.NpcLifeStats;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.model.templates.walker.RouteStep;
import org.lightning.digital.game.model.templates.walker.WalkerTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.DispelCategoryType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillSubType;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.skillengine.properties.FirstTargetAttribute;
import org.lightning.digital.game.skillengine.properties.Properties;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.KnownList;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer
 */
@AIName("npc")
public class NpcAI2 extends AITemplate {
	
	private boolean isForced = false;
	private Map<Integer, Future<?>> npcAiTasks = new HashMap<>();	

	@Override
	public Npc getOwner() {
		return (Npc) super.getOwner();
	}

	protected NpcTemplate getObjectTemplate() {
		return getOwner().getObjectTemplate();
	}

	protected SpawnTemplate getSpawnTemplate() {
		return getOwner().getSpawn();
	}

	protected NpcLifeStats getLifeStats() {
		return getOwner().getLifeStats();
	}

	protected Race getRace() {
		return getOwner().getRace();
	}

	protected TribeClass getTribe() {
		return getOwner().getTribe();
	}

	protected EffectController getEffectController() {
		return getOwner().getEffectController();
	}

	protected KnownList getKnownList() {
		return getOwner().getKnownList();
	}

	protected AggroList getAggroList() {
		return getOwner().getAggroList();
	}
	
	protected NpcSkillList getSkillList() {
		return getOwner().getSkillList();
	}

	protected VisibleObject getCreator() {
		return getOwner().getCreator();
	}

	/**
	 * DEPRECATED as movements will be processed as commands only from ai
	 */
	protected NpcMoveController getMoveController() {
		return getOwner().getMoveController();
	}

	protected int getNpcId() {
		return getOwner().getNpcId();
	}

	protected int getCreatorId() {
		return getOwner().getCreatorId();
	}
	
	protected boolean isInRange(VisibleObject object, int range) {
		return MathUtil.isIn3dRange(getOwner(), object, range);
	}

	@Override
	@AIListenable(type = AIEventType.ACTIVATE)
	protected void handleActivate() {
		ActivateEventHandler.onActivate(this);
	}

	@Override
	@AIListenable(type = AIEventType.DEACTIVATE)
	protected void handleDeactivate() {
		ActivateEventHandler.onDeactivate(this);
	}

	@Override
	@AIListenable(type = AIEventType.SPAWNED)
	protected void handleSpawned() {
		SpawnEventHandler.onSpawn(this);
		if (getSkillList().getUseInSpawnedSkill() != null) {
			int skillId = getSkillList().getUseInSpawnedSkill().getSkillId();
			int skillLevel = getSkillList().getSkillLevel(skillId);
			AI2Actions.targetSelf(this);
			SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, getOwner()).useNoAnimationSkill();
		}
	}

	@Override
	@AIListenable(type = AIEventType.RESPAWNED)
	protected void handleRespawned() {
		SpawnEventHandler.onRespawn(this);
		if (getSkillList().getUseInSpawnedSkill() != null) {
			int skillId = getSkillList().getUseInSpawnedSkill().getSkillId();
			int skillLevel = getSkillList().getSkillLevel(skillId);
			AI2Actions.targetSelf(this);
			SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, getOwner()).useNoAnimationSkill();
		}
	}

	@Override
	@AIListenable(type = AIEventType.DESPAWNED)
	protected void handleDespawned() {
		if (poll(AIQuestion.CAN_SHOUT))
			ShoutEventHandler.onBeforeDespawn(this);
		SpawnEventHandler.onDespawn(this);
	}

	@Override
	@AIListenable(type = AIEventType.DIED)
	protected void handleDied() {
		DiedEventHandler.onSimpleDie(this);
	}

	@Override
	@AIListenable(type = AIEventType.MOVE_ARRIVED)
	protected void handleMoveArrived() {
		if (!poll(AIQuestion.CAN_SHOUT) || getSpawnTemplate().getWalkerId() == null)
			return;
		ShoutEventHandler.onReachedWalkPoint(this);
	}

	@Override
	@AIListenable(type = AIEventType.TARGET_CHANGED)
	protected void handleTargetChanged(Creature creature) {
		super.handleMoveArrived();
		if (!poll(AIQuestion.CAN_SHOUT))
			return;
		ShoutEventHandler.onSwitchedTarget(this, creature);
	}

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		switch (question) {
			case SHOULD_DECAY:
				return NpcAIPolls.shouldDecay(this);
			case SHOULD_RESPAWN:
				return NpcAIPolls.shouldRespawn(this);
			case SHOULD_REWARD:
				return AIAnswers.POSITIVE;
			case SHOULD_LOOT:
				return AIAnswers.POSITIVE;
			case CAN_SHOUT:
				return isMayShout() ? AIAnswers.POSITIVE : AIAnswers.NEGATIVE;
			default:
				return null;
		}
	}
	
	/**
	 * Knowlist
	 */
	public void knowlist(float range) {
		getPosition().getWorldMapInstance().getPlayersInside().stream().filter(player -> MathUtil.isIn3dRange(player, getOwner(), range)).forEach(player -> {
			player.updateKnownlist();
		});
	}
	
	/**
	 * Spawn walker
	 */
	public void sp(List<Npc> npcs, List<Future<?>> tasks, int npcId, float x, float y, float z, byte h, int spawnTime, String walkerId, boolean isRun) {
		sp(npcs, tasks, npcId, x, y, z, h, spawnTime, 0, 0, walkerId, isRun);
	}
	
	public void sp(List<Npc> npcs, List<Future<?>> tasks, int npcId, float x, float y, float z, byte h, int spawnTime, int walkTime, int randomWalk, String walkerId, boolean isRun) {
		tasks.add(ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				Npc npc = (Npc) spawn(npcId, x, y, z, h);
				npcs.add(npc);			
				setWalkerNpc(npc, walkTime, randomWalk, walkerId, isRun);
			}
		}, spawnTime));
	}
	
	public void setWalkerNpc(Npc npc, final int walkTime, final int randomWalk, final String walkerId, final boolean isRun) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				boolean isWalking = false;
				if (randomWalk == 0 && !walkerId.isEmpty()) {					
					isWalking = true;
					npc.getSpawn().setWalkerId(walkerId);
				}
				else {
					isWalking = true;
					npc.getSpawn().setRandomWalk(randomWalk);
				}
				startWalkerNpc(npc, isWalking, isRun);							
			}
		}, walkTime);	
	}
	
	public void startWalkerNpc(Npc npc, boolean isWalking, boolean isRun) {
		if (isWalking)
			WalkManager.startWalking((NpcAI2) npc.getAi2());
		
		if (isRun)
			npc.setState(1);
		else
			npc.setState(CreatureState.WALKING);

		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));	
	}
	
	/**
	 * Move control walker route step
	 */
	public boolean isWalkerRouteStep(Npc npc, int step) {
		WalkerTemplate template = DataManager.WALKER_DATA.getWalkerTemplate(npc.getSpawn().getWalkerId());
        if (template != null) {
        	for (RouteStep route : template.getRouteSteps()) {
            	if ((route.getRouteStep() == step) && MathUtil.getDistance(npc, route.getX(), route.getY(), route.getZ()) < 3)
            		return true;          		
            }
        }
        return false;
	}

	@Override
	public boolean isMayShout() {
		// temp fix, we shouldn't rely on it because of inheritance
		if (AIConfig.SHOUTS_ENABLE)
			return getOwner().mayShout(0);
		return false;
	}
	
	@Override
	protected void handleMoveValidate() {
		MoveEventHandler.onMoveValidate(this);
	}
	
	@Override
	protected void handleCreatureMoved(Creature creature) {
		CreatureEventHandler.onCreatureMoved(this, creature);
	}

	public boolean isMoveSupported() {
		return getOwner().getGameStats().getMovementSpeedFloat() > 0 && !this.isInSubState(AISubState.FREEZE);
	}

    /**
	 * Send message
	 */
    protected void sendMsg(int msg) {
		sendMsg(msg, 1000);
	}

	protected void sendMsg(int msg, int time) {
		sendMsg(getOwner().getNpcId(), msg, time);
	}

	protected void sendMsg(int npcId, int msg, int time) {
		sendMsg(npcId, msg, 1, time);
	}

	protected void sendMsg(int npcId, int msg, int color, int time) {
		if (getNpcId() == npcId)
			NpcShoutsService.getInstance().sendMsg(getOwner(), msg, getObjectId(), color, time);
	}
	
	protected void sendMsgNpc(int msg, int npcId) {
		sendMsgNpc(msg, npcId, 0);
    }
	
	protected void sendMsgNpc(int msg, int npcId, int delay) {
    	NpcShoutsService.getInstance().sendMsg(getNpc(npcId), msg, getNpc(npcId).getObjectId(), 1, delay);
    }

	protected void sendMsgSystem(int msg) {
		sendMsgSystem(msg, 1000);
	}

	protected void sendMsgSystem(int msg, int time) {
		NpcShoutsService.getInstance().sendMsg(getOwner(), msg, time);
	}
	
	protected void sendMsgInstance(int msg) {
		sendMsgInstance(msg, 0);
	}
	
	protected void sendMsgInstance(int msg, int time) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), msg, time);
    }
	
	/**
	 * Despawn \ Kill
	 */
	public void despawnNpc(Npc npc) {
		if (npc != null) 
			npc.getController().onDelete();
	}

	public void despawnNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			if (npc != null)
				npc.getController().onDelete();
		}
	}

	public void onDieNpc(Npc npc) {
		if (npc != null && !npc.getLifeStats().isAlreadyDead())
			npc.getController().onDie(npc);
	}

	public void onDieNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			if (npc != null && !npc.getLifeStats().isAlreadyDead())
				npc.getController().onDie(npc);
		}
	}
	
	public List<Npc> getNpcs() {
		return getPosition().getWorldMapInstance().getNpcs();
	}
	
	public List<Npc> getNpcs(int npcId) {
		return getPosition().getWorldMapInstance().getNpcs(npcId);
	}

	public Npc getNpc(int npcId) {
		return getPosition().getWorldMapInstance().getNpc(npcId);
	}
	
	/**
	 * Skill cast start
	 */
	public void useSkillProp(Npc npc, int skillId) {
		useSkillProp(npc, null, skillId, 0);
	}
	
	public void useSkillProp(Npc npc, int skillId, int delay) {
		useSkillProp(npc, null, skillId, delay);
	}
	
	public void useSkillProp(Npc npc, Creature target, int skillId) {
		useSkillProp(npc, target, skillId, 0);
	}
	
	public void useSkillProp(Npc npc, Creature target, int skillId, int delay) {
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (template != null) {
			Properties properties = template.getProperties();
			int skillLevel = template.getLvl();
			if (properties != null) {
				FirstTargetAttribute firstTarget = properties.getFirstTarget();
				if (firstTarget != null) {
					switch (firstTarget) {
						case ME:
							if (template.getSubType() != SkillSubType.BUFF || template.getSubType() != SkillSubType.NONE) 
								npc.setTarget(npc);
							
							skillTarget(skillId, skillLevel, npc, delay);
							break;
						default:
							Creature creature = npc.getAggroList().getMostHated();
							if (target == null && creature != null)
								npc.setTarget(creature);
							else {
								if (template.getSubType() != SkillSubType.ATTACK) 
									npc.setTarget(npc);
							}
							
							skillTarget(skillId, skillLevel, target == null ? (Creature) npc.getTarget() : target, delay, true);
							break;
					}
				}
			}
		}
	}
	
	/**
	 * Skill use target
	 */
	private void skillTarget(final int skillId, final int skillLevel, final Creature target, int delay) {	
		skillTarget(skillId, skillLevel, target, delay, false);
	}
	
	private void skillTarget(final int skillId, final int skillLevel, final Creature target, int delay, boolean isUpdate) {	
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				SkillEngine.getInstance().getSkill(getOwner(), skillId, skillLevel, target).useNoAnimationSkill();	
				
				if (isUpdate)
					updateStatus(getOwner(), target, skillId);
			}
		}, delay);
	}
	
	public void skillTargetObject(final Npc npc, final Creature target, final int skillId) {	
		skillTargetObject(npc, target, skillId, 0);
	}
	
	public void skillTargetObject(final Creature owner, final Creature target, final int skillId, int delay) {	
		ThreadPoolManager.getInstance().schedule(() -> {
			owner.setTarget(target);
			SkillEngine.getInstance().getSkill(owner, skillId, 1, target).useNoAnimationSkill();
		}, delay);
	}
	/**
	 * Skill cast end
	 */
	private void updateStatus(final Npc npc, final Creature target, int skillId) {	
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (template != null) {
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					startAttack();
				}
			}, template.getDuration() + 2000);
		}	
	}
	
	/**
	 * think false
	 */
	public void stopAttack() {
		getOwner().unsetState(CreatureState.WEAPON_EQUIPPED);
		getOwner().setState(1);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getObjectId()));
	}
	
	/**
	 * think true
	 */
	public void startAttack() {
		PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.ATTACKMODE_IN_STANDING, 0, getObjectId()));
		
		Creature creature = getAggroList().getMostHated();
		if (creature == null || creature.getLifeStats().isAlreadyDead() || !getOwner().canSee(creature)) {
			setStateIfNot(AIState.FIGHT);
			think();
		}
		else {
			getMoveController().abortMove();
			getOwner().setTarget(creature);
			getOwner().getGameStats().renewLastAttackTime();
			getOwner().getGameStats().renewLastAttackedTime();
			getOwner().getGameStats().renewLastChangeTargetTime();
			getOwner().getGameStats().renewLastSkillTime();
			setStateIfNot(AIState.FIGHT);
			
			if (MathUtil.getDistance(getOwner(), creature) > getOwner().getObjectTemplate().getAttackRange())
				handleMoveValidate();
			else
				handleCreatureAggro(creature);
		}
	}
	
	/**
	 * Auto aggressive
	 * @param delay
	 */
	public void startAttack(final int delay) {
		try {
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					Player player = getRandomTargetPc(1000);
					if (player != null && player.getAccessLevel() == 0) {
						setStateIfNot(AIState.WALKING);
						getOwner().setTarget(player);
						PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
						getOwner().getMoveController().moveToTargetObject();
						getOwner().getAggroList().startHate(player);				
					}
				}
			}, delay);
		}
		catch (Exception e) {}
	}
	
	/**
	 * Radom target Pc
	 */
	public Player getRandomTargetPc(float distance) {
		List<Player> players = new ArrayList<Player>();
		getKnownList().getKnownPlayers().values().stream().filter(player -> !PlayerActions.isAlreadyDead(player) && MathUtil.isIn3dRange(player, getOwner(), distance)).forEach(player -> {
			players.add(player);
		});
		return !players.isEmpty() ? players.get(Rnd.get(players.size())) : null;
	}
	
	/**
	 * Check position to 
	 * finish Attack
	 */
	protected void forcedChekPosition(final float range) {
		npcAiTasks.put(1, ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				Npc npc = getOwner();
				if (!isForced && !MathUtil.isIn3dRange(npc.getSpawn().getX(), npc.getSpawn().getY(), npc.getSpawn().getZ(), npc.getX(), npc.getY(), npc.getZ(), range)) {
					isForced = true;
					forcedStopAttack();	
				}
			}
		}, 5000, 5000));
	}
	
	protected void cancelCheckPosition() {
		stopNpcAiTask(1);
	}
	
	protected void stopNpcAiTask(int type) {
		if (npcAiTasks != null && npcAiTasks.containsKey(type)) {
			npcAiTasks.get(type).cancel(true);
			npcAiTasks.remove(type);
		}
	}
	
	/**
	 * Stop attack
	 */
	protected void forcedStop() {
		AttackEventHandler.onFinishAttack(this);

        for (Effect ef : this.getEffectController().getAbnormalEffects()) {
			DispelCategoryType category = ef.getSkillTemplate().getDispelCategory();
			if (category == DispelCategoryType.DEBUFF || category == DispelCategoryType.DEBUFF_MENTAL || 
				category == DispelCategoryType.DEBUFF_PHYSICAL || category == DispelCategoryType.ALL) {
				ef.endEffect();
				this.getEffectController().clearEffect(ef);
			}
		}
        super.handleBackHome();
	}
	
	/**
	 * Finish attack
	 */
	protected void forcedStopAttack() {
		final Npc npc = getOwner();
		forcedStop(); 
		
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				// Hide in to spawn position
				TeleportService2.teleportTo(npc, npc.getSpawn().getX(), npc.getSpawn().getY(), npc.getSpawn().getZ(), (byte) npc.getSpawn().getHeading());
				PacketSendUtility.broadcastPacketAndReceive(npc, new SM_FORCED_MOVE(npc, npc));
				knowlist(1500);
				cancelCheckPosition();
				
				ThreadPoolManager.getInstance().schedule(new Runnable() {

					@Override
					public void run() {
						isForced = false;
					}
				}, 5000);
			}
		}, 1500);
	}
	
	/**
	 * Stop tasks
	 */
	protected void stopTask(List<Future<?>> tasks) {
		ListIterator<Future<?>> iterList = tasks.listIterator();
		while (iterList.hasNext()) {
			Future<?> future = iterList.next();
			if (future != null && !future.isCancelled())
				future.cancel(true);
			
			iterList.remove();
		}
	}
}
