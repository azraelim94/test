package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementMonster")
public class AchievementMonster {

	@XmlAttribute(name = "var")
	protected int var;
	@XmlAttribute(name = "start_var")
	protected Integer startVar = 0;
	@XmlAttribute(name = "end_var", required = true)
	protected int endVar;
	@XmlAttribute(name = "npc_ids", required = true)
	protected List<Integer> npcIds;
	@XmlAttribute(name = "spawner_object")
	protected int spawnerObject;

	public int getVar() {
		return var;
	}

	public Integer getStartVar() {
		return startVar;
	}

	public int getEndVar() {
		return endVar;
	}

	public List<Integer> getNpcIds() {
		return npcIds;
	}

	public int getSpawnerObject() {
		return spawnerObject;
	}

}
