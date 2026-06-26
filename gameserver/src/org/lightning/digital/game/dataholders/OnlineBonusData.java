package org.lightning.digital.game.dataholders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.templates.onlinebonus.Bonus;

/**
 * 
 * @author ViAl
 * 
 */
public class OnlineBonusData {
	
	public static int MAXIMUM_ONLINE = 0;
	
	@XmlElement(name = "bonus")
	private List<Bonus> bonuses;

	@XmlTransient
	private Map<Integer, Bonus> bonusData = new HashMap<>();
	
	public Bonus getBonusForTime(int timeInMinutes) {
		return bonusData.get(timeInMinutes);
	}

	void afterUnmarshal(Unmarshaller u, Object parent) {
		bonusData.clear();
		for (Bonus bonus : bonuses) {
			bonusData.put(bonus.getTimeInMinutes(), bonus);
			if(bonus.getTimeInMinutes() > MAXIMUM_ONLINE)
				MAXIMUM_ONLINE = bonus.getTimeInMinutes();
		}
		bonuses.clear();
		bonuses = null;
	}

	public int size() {
		return bonusData.size();
	}
}
