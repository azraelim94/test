package org.lightning.digital.game.engines.achievements.models;

import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticObject;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
public class AchievementEnv {

	private VisibleObject visibleObject;
	private Player player;
	private int achievementId;
	private int difficult;

	/**
	 * @param visibleObject
	 * @param player
	 * @param achievementId
	 */
	public AchievementEnv(VisibleObject visibleObject, Player player, Integer achievementId) {
		super();
		this.visibleObject = visibleObject;
		this.player = player;
		this.achievementId = achievementId;
	}

	/**
	 * @return the visibleObject
	 */
	public VisibleObject getVisibleObject() {
		return visibleObject;
	}

	/**
	 * @param visibleObject the visibleObject to set
	 */
	public void setVisibleObject(VisibleObject visibleObject) {
		this.visibleObject = visibleObject;
	}

	/**
	 * @return the player
	 */
	public Player getPlayer() {
		return player;
	}

	/**
	 * @param player the player to set
	 */
	public void setPlayer(Player player) {
		this.player = player;
	}

	/**
	 * @return the achievementId
	 */
	public Integer getAchievementId() {
		return achievementId;
	}

	/**
	 * @param achievementId the achievementId to set
	 */
	public void setAchievementId(Integer achievementId) {
		this.achievementId = achievementId;
	}

	public int getTargetId() {
		if (visibleObject == null) {
			return 0;
		}
		else if (visibleObject instanceof Npc) {
			return ((Npc) visibleObject).getNpcId();
		}
		else if (visibleObject instanceof Gatherable) {
			return ((Gatherable) visibleObject).getObjectTemplate().getTemplateId();
		}
		else if (visibleObject instanceof StaticObject) {
			return ((StaticObject) visibleObject).getObjectTemplate().getTemplateId();
		}
		return 0;
	}

	public void setDifficult(int difficult) {
		this.difficult = difficult;
	}

	public int getDifficult() {
		return this.difficult;
	}

}
