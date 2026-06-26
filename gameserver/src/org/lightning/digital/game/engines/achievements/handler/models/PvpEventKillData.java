package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.Iterator;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.PvpEventKillHandler;
import org.lightning.digital.game.engines.events.templates.CustomEvent;

/**
 * @author ViAl
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PvpEventKillData")
public class PvpEventKillData extends XMLAchievement {

	@XmlAttribute(name = "event_ids", required = true)
	protected List<Integer> eventIds;
	@XmlAttribute(name = "kills_count")
	protected int killsCount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		if (eventIds.size() == 1 && eventIds.contains(0)) {
			Iterator<CustomEvent> itr = DataManager.CUSTOM_EVENTS_DATA.getCustomEvents().iterator();
			eventIds.clear();
			while (itr.hasNext()) {
				CustomEvent template = itr.next();
				eventIds.add(template.getEventId());
			}
		}
		PvpEventKillHandler template = new PvpEventKillHandler(id, eventIds, killsCount);
		achievementEngine.addAchievementHandler(template);
	}

}
