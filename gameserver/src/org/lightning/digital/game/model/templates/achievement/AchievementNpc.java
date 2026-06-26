package org.lightning.digital.game.model.templates.achievement;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Source
 */
public class AchievementNpc {

	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(AchievementNpc.class);

	private final HashSet<Integer> onAchievementStart;
	private final List<Integer> onKillEvent;
	private final List<Integer> onTalkEvent;
	private final List<Integer> onAttackEvent;
	private final List<Integer> onAddAggroListEvent;
	private final List<Integer> onAtDistanceEvent;
	private final int npcId;
	private final int achievementRange;
	private HashSet<Integer> allAchievementIds;
	private boolean wasSpawned;

	public AchievementNpc(int npcId, int achievementRange) {
		this.npcId = npcId;
		this.achievementRange = achievementRange;
		onAchievementStart = new HashSet<Integer>(0);
		onKillEvent = new ArrayList<Integer>(0);
		onTalkEvent = new ArrayList<Integer>(0);
		onAttackEvent = new ArrayList<Integer>(0);
		onAddAggroListEvent = new ArrayList<Integer>(0);
		onAtDistanceEvent = new ArrayList<Integer>(0);
		allAchievementIds = new HashSet<Integer>(0);
	}

	public AchievementNpc(int npcId) {
		this(npcId, 20);
	}

	private void registerCanAct(int achievementId, int npcId) {
		allAchievementIds.add(achievementId);
		AchievementEngine.getInstance().registerActNpc(achievementId, npcId);
	}

	public void addOnAchievementStart(int achievementId) {
		if (!onAchievementStart.contains(achievementId)) {
			onAchievementStart.add(achievementId);
			allAchievementIds.add(achievementId);
		}
	}

	public HashSet<Integer> getOnAchievementStart() {
		return onAchievementStart;
	}

	public void addOnAttackEvent(int achievementId) {
		if (!onAttackEvent.contains(achievementId)) {
			onAttackEvent.add(achievementId);
			allAchievementIds.add(achievementId);
		}
	}

	public List<Integer> getOnAttackEvent() {
		return onAttackEvent;
	}

	public void addOnKillEvent(int achievementId) {
		if (!onKillEvent.contains(achievementId)) {
			onKillEvent.add(achievementId);
			registerCanAct(achievementId, npcId);
		}
	}

	public List<Integer> getOnKillEvent() {
		return onKillEvent;
	}

	public void addOnTalkEvent(int achievementId) {
		if (!onTalkEvent.contains(achievementId)) {
			onTalkEvent.add(achievementId);
			registerCanAct(achievementId, npcId);
		}
	}

	public List<Integer> getOnTalkEvent() {
		return onTalkEvent;
	}

	public void addOnAddAggroListEvent(int achievementId) {
		if (!onAddAggroListEvent.contains(achievementId)) {
			onAddAggroListEvent.add(achievementId);
			registerCanAct(achievementId, npcId);
		}
	}

	public List<Integer> getOnAddAggroListEvent() {
		return onAddAggroListEvent;
	}

	public void addOnAtDistanceEvent(int achievementId) {
		if (!onAtDistanceEvent.contains(achievementId)) {
			onAtDistanceEvent.add(achievementId);
			registerCanAct(achievementId, npcId);
		}
	}

	public List<Integer> getOnDistanceEvent() {
		return onAtDistanceEvent;
	}

	public int getNpcId() {
		return npcId;
	}

	/**
	 * The method returns achievement ids which handlers must be asked for constant spawn requirements. Is cleaned once SpawnEngine spawns them.
	 *
	 * @return
	 */
	public HashSet<Integer> getNotCheckedAchievementIds() {
		return allAchievementIds;
	}

	public boolean isWasSpawned() {
		return wasSpawned;
	}

	public void setWasSpawned(boolean wasSpawned) {
		if (wasSpawned) {
			this.wasSpawned = wasSpawned;
			allAchievementIds.clear();
		}
	}

	public int getAchievementRange() {
		return achievementRange;
	}

}
