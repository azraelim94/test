package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.KillSpawned;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "HuntSpawnedData")
public class HuntSpawnedData extends HuntData {

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<List<Integer>, AchievementMonster> spawnedMonsters = new FastMap<List<Integer>, AchievementMonster>();
		for (AchievementMonster m : monster) {
			spawnedMonsters.put(m.getNpcIds(), m);
		}
		KillSpawned template = new KillSpawned(id, spawnedMonsters);
		achievementEngine.addAchievementHandler(template);
	}

}
