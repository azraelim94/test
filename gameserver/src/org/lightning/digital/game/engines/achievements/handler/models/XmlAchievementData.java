package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.handler.xml.events.OnKillAchievementEvent;
import org.lightning.digital.game.engines.achievements.handler.xml.events.OnTalkAchievementEvent;
import org.lightning.digital.game.engines.achievements.templates.XmlAchievement;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "XmlAchievement", propOrder = {"onTalkEvent", "onKillEvent"})
public class XmlAchievementData extends XMLAchievement {

	@XmlElement(name = "on_talk_event")
	protected List<OnTalkAchievementEvent> onTalkEvent;
	@XmlElement(name = "on_kill_event")
	protected List<OnKillAchievementEvent> onKillEvent;
	@XmlAttribute(name = "start_npc_id")
	protected Integer startNpcId;
	@XmlAttribute(name = "end_npc_id")
	protected Integer endNpcId;

	/**
	 * Gets the value of the onTalkEvent property.
	 * <p>
	 * This accessor method returns a reference to the live list, not a snapshot. Therefore any modification you make to the returned list will be present
	 * inside the JAXB object. This is why there is not a <CODE>set</CODE> method for the onTalkEvent property.
	 * <p>
	 * For example, to add a new item, do as follows:
	 *
	 * <pre>
 getOnTalkAchievementEvent().add(newItem);
 </pre>
	 * <p>
	 * Objects of the following type(s) are allowed in the list {@link OnTalkAchievementEvent }
	 *
	 * @return
	 */
	public List<OnTalkAchievementEvent> getOnTalkEvent() {
		if (onTalkEvent == null) {
			onTalkEvent = new ArrayList<OnTalkAchievementEvent>();
		}
		return this.onTalkEvent;
	}

	/**
	 * Gets the value of the onKillEvent property.
	 * <p>
	 * This accessor method returns a reference to the live list, not a snapshot. Therefore any modification you make to the returned list will be present
	 * inside the JAXB object. This is why there is not a <CODE>set</CODE> method for the onKillEvent property.
	 * <p>
	 * For example, to add a new item, do as follows:
	 *
	 * <pre>
 getOnKillAchievementEvent().add(newItem);
 </pre>
	 * <p>
	 * Objects of the following type(s) are allowed in the list {@link OnKillAchievementEvent }
	 *
	 * @return
	 */
	public List<OnKillAchievementEvent> getOnKillEvent() {
		if (onKillEvent == null) {
			onKillEvent = new ArrayList<OnKillAchievementEvent>();
		}
		return this.onKillEvent;
	}

	/**
	 * Gets the value of the startNpcId property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getStartNpcId() {
		return startNpcId;
	}

	/**
	 * Gets the value of the endNpcId property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getEndNpcId() {
		return endNpcId;
	}

	@Override
	public void register(AchievementEngine achievementEngine) {
		achievementEngine.addAchievementHandler(new XmlAchievement(this));
	}

}
