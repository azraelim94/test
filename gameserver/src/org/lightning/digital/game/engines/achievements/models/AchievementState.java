package org.lightning.digital.game.engines.achievements.models;

import java.sql.Timestamp;
import java.util.Calendar;

import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Source
 */
public class AchievementState {

	private final int achievementId;
	private AchievementVars achievementVars;
	private int achievementFlags;
	private AchievementStatus status;
	private Timestamp completeTime;
	private Integer reward;
	private PersistentState persistentState;

	private static final Logger log = LoggerFactory.getLogger(AchievementState.class);

	public AchievementState(int achievementId, AchievementStatus status, int achievementVars, int flags, Integer reward, Timestamp completeTime) {
		this.achievementId = achievementId;
		this.status = status;
		this.achievementVars = new AchievementVars(achievementVars);
		this.achievementFlags = flags;
		this.reward = reward;
		this.completeTime = completeTime;
		this.persistentState = PersistentState.NEW;
	}

	public AchievementState(int achievementId, AchievementStatus status, int achievementVars, Integer reward, Timestamp completeTime) {
		this(achievementId, status, achievementVars, 0, reward, completeTime);
	}

	public AchievementVars getAchievementVars() {
		return achievementVars;
	}

	/**
	 * @param id
	 * @param var
	 */
	public void setAchievementVarById(int id, int var) {
		achievementVars.setVarById(id, var);
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	/**
	 * @param id
	 * @return Achievement var by id.
	 */
	public int getAchievementVarById(int id) {
		return achievementVars.getVarById(id);
	}

	public void setUpdateRequired() {
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public AchievementStatus getStatus() {
		return status;
	}

	public void setStatus(AchievementStatus status) {
		if (status == AchievementStatus.COMPLETE && this.status != AchievementStatus.COMPLETE)
			updateCompleteTime();
		this.status = status;
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public Timestamp getCompleteTime() {
		return completeTime;
	}

	public void setCompleteTime(Timestamp time) {
		completeTime = time;
	}

	public void updateCompleteTime() {
		completeTime = new Timestamp(Calendar.getInstance().getTimeInMillis());
	}

	public int getAchievementId() {
		return achievementId;
	}

	public void setReward(Integer reward) {
		this.reward = reward;
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public Integer getReward() {
		if (reward == null) {
			log.warn("No reward for the achievement " + achievementId);
		}
		else {
			return reward;
		}
		return 0;
	}

	/**
	 * @return the pState
	 */
	public PersistentState getPersistentState() {
		return persistentState;
	}

	/**
	 * @param persistentState
	 *                        the pState to set
	 */
	public void setPersistentState(PersistentState persistentState) {
		switch (persistentState) {
			case UPDATE_REQUIRED:
				if (this.persistentState == PersistentState.NEW)
					break;
			default:
				this.persistentState = persistentState;
		}
	}

	/**
	 * Possibly it is the second set of achievement vars, now are named as flags
	 *
	 * @return the achievementFlags
	 */
	public int getFlags() {
		return achievementFlags;
	}

	/**
	 * Possibly it is the second set of achievement vars, now are named as flags
	 *
	 * @param achievementFlags the achievementFlags to set
	 */
	public void setFlags(int achievementFlags) {
		this.achievementFlags = achievementFlags;
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public int getStepGroup() {
		return achievementFlags >> 6;
	}

	public void setStepGroup(int groupNumber) {
		setFlags(groupNumber << 6);
	}

}
