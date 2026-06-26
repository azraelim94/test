package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.Iterator;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.PvpWorldKill;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PvpWorldKillData")
public class PvpWorldKillData extends XMLAchievement {

	@XmlAttribute(name = "worlds", required = true)
	protected List<Integer> worldIds;
	@XmlAttribute(name = "amount")
	protected int amount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		if (worldIds.size() == 1 && worldIds.contains(0)) {
			Iterator<WorldMapTemplate> itr = DataManager.WORLD_MAPS_DATA.iterator();
			worldIds.clear();
			while (itr.hasNext()) {
				WorldMapTemplate template = itr.next();
				worldIds.add(template.getMapId());
			}
		}
		PvpWorldKill template = new PvpWorldKill(id, worldIds, amount);
		achievementEngine.addAchievementHandler(template);
	}

}
