package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementNpcInfos")
public class AchievementNpcInfos {

	@XmlAttribute(name = "npc_id", required = true)
	protected int npcId;
	@XmlAttribute(name = "var", required = true)
	protected int var;
	@XmlAttribute(name = "achievement_dialog", required = true)
	protected int dialogAction;
	@XmlAttribute(name = "close_dialog")
	protected int closeDialog;
	@XmlAttribute(name = "movie")
	protected int movie;

	/**
	 * Gets the value of the npcId property.
	 *
	 * @return
	 */
	public int getNpcId() {
		return npcId;
	}

	/**
	 * Gets the value of the var property.
	 *
	 * @return
	 */
	public int getVar() {
		return var;
	}

	/**
	 * Gets the value of the dialogAction property.
	 *
	 * @return
	 */
	public int getAchievementDialog() {
		return dialogAction;
	}

	/**
	 * Gets the value of the closeDialog property.
	 *
	 * @return
	 */
	public int getCloseDialog() {
		return closeDialog;
	}

	/**
	 * @return the movie
	 */
	public int getMovie() {
		return movie;
	}

	/**
	 * @param movie the movie to set
	 */
	public void setMovie(int movie) {
		this.movie = movie;
	}

}
