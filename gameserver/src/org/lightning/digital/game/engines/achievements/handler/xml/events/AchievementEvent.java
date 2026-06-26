package org.lightning.digital.game.engines.achievements.handler.xml.events;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.handler.xml.conditions.AchievementConditions;
import org.lightning.digital.game.engines.achievements.handler.xml.operations.AchievementOperations;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementEvent", propOrder = {"conditions", "operations"})
@XmlSeeAlso({OnKillAchievementEvent.class, OnTalkAchievementEvent.class})
public abstract class AchievementEvent {

	protected AchievementConditions conditions;
	protected AchievementOperations operations;
	@XmlAttribute
	protected List<Integer> ids;

	public boolean operate(AchievementEnv env) {
		return false;
	}

	/**
	 * Gets the value of the ids property.
	 * <p>
	 * This accessor method returns a reference to the live list, not a snapshot. Therefore any modification you make to the returned list will be present
	 * inside the JAXB object. This is why there is not a <CODE>set</CODE> method for the ids property.
	 * <p>
	 * For example, to add a new item, do as follows:
	 *
	 * <pre>
	 * getIds().add(newItem);
	 * </pre>
	 * <p>
	 * Objects of the following type(s) are allowed in the list {@link Integer }
	 *
	 * @return
	 */
	public List<Integer> getIds() {
		if (ids == null) {
			ids = new ArrayList<Integer>();
		}
		return this.ids;
	}

}
