package org.lightning.digital.game.model.templates.onlinebonus;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 
 * @author WeRn
 * 
 */
@XmlRootElement(name = "bonus")
public class Bonus {

	@XmlElement(name = "reward_item")
	private List<RewardItem> rewardItems;
	
	@XmlAttribute(name = "time_mins")
	private int timeMins;
	
	@XmlAttribute(name = "toll")
	private int toll;
	
	@XmlAttribute(name = "kinah")
	private long kinah;
	
	@XmlAttribute(name = "ap")
	private int ap;
	
	@XmlAttribute(name = "gp")
	private int gp;
	
	@XmlAttribute(name = "premium_reward")
	private boolean premiumReward;
	
	@XmlAttribute(name = "random")
	private boolean random;
	
	@XmlAttribute(name = "reset_time")
	private boolean resetTime;
	
	@XmlAttribute(name = "inventory_bonus")
	private boolean inventoryBonus;

	public List<RewardItem> getRewardItems() {
		return rewardItems;
	}

	public int getTimeInMinutes() {
		return timeMins;
	}

	public int getToll() {
		return toll;
	}

	public long getKinah() {
		return kinah;
	}
	
	public int getAp() {
		return ap;
	}
	
	public int getGp() {
		return gp;
	}
	
	public boolean isPremiumReward() {
		return premiumReward;
	}
	
	public boolean isRandomReward() {
		return random;
	}

	public boolean isResetTime() {
		return resetTime;
	}

	public boolean isInventoryBonus() {
		return inventoryBonus;
	}
}
