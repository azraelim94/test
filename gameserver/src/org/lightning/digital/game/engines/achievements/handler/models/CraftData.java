package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Craft;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementCraftData")
public class CraftData extends XMLAchievement {

	@XmlElement(name = "item", required = true)
	protected List<AchievementItem> items;

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<Integer, AchievementItem> craftItems = new FastMap<Integer, AchievementItem>();
		for (AchievementItem item : items) {
			craftItems.put(item.getId(), item);
		}
		Craft achievementTemplate = new Craft(id, craftItems);
		achievementEngine.addAchievementHandler(achievementTemplate);
	}

}
