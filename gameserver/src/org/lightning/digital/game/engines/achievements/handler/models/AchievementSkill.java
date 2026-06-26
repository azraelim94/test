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
@XmlType(name = "AchievementSkill")
public class AchievementSkill {

	@XmlAttribute(name = "var")
	protected int var = 0;
	@XmlAttribute(name = "id", required = true)
	protected int id;
	@XmlAttribute(name = "level", required = true)
	protected int level;

	public int getVar() {
		return var;
	}

	public int getId() {
		return id;
	}

	public int getLevel() {
		return level;
	}

}
