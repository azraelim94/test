package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Hunt;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "HuntData", propOrder = {"monster"})
@XmlSeeAlso({HuntSpawnedData.class})
public class HuntData extends XMLAchievement {

	@XmlElement(name = "monster", required = true)
	protected List<AchievementMonster> monster;
	@XmlAttribute(name = "aggro_start_npcs")
	protected List<Integer> aggroNpcs;
	@XmlAttribute(name = "start_dist_npc_id")
	protected int startDistanceNpc;
	@XmlAttribute(name = "all")
	protected boolean isAll = true;

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<AchievementMonster, Set<Integer>> monsterNpcs = new FastMap<AchievementMonster, Set<Integer>>();
		for (AchievementMonster m : monster) {
				monsterNpcs.put(m, new HashSet<Integer>(m.getNpcIds()));
		}
		Hunt template = new Hunt(id, monsterNpcs, aggroNpcs, startDistanceNpc, isAll);
		achievementEngine.addAchievementHandler(template);
	}

}
