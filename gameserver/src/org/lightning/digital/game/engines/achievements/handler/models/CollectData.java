package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Collect;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CollectData")
public class CollectData extends XMLAchievement {

	@XmlElement(name = "item", required = true)
	protected List<AchievementItem> items;
	@XmlAttribute(name = "all")
	protected boolean isAll = true;

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<Integer, AchievementItem> collectItems = new FastMap<Integer, AchievementItem>();
		for (AchievementItem item : items) {
			collectItems.put(item.getId(), item);
		}
		Collect template = new Collect(id, collectItems, isAll);
		achievementEngine.addAchievementHandler(template);
	}

}
