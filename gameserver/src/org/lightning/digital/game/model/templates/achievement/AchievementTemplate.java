package org.lightning.digital.game.model.templates.achievement;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlList;
import javax.xml.bind.annotation.XmlType;

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Achievement")
public class AchievementTemplate {

	@XmlElement(name = "start_conditions")
	protected List<XMLStartCondition> startConds;
	@XmlList
	@XmlElement(name = "class_permitted")
	protected List<PlayerClass> classPermitted;
	@XmlElement(name = "gender_permitted")
	protected Gender genderPermitted;
	@XmlElement(name = "rewards")
	protected List<AchievementRewards> rewards;
	@XmlElement(name = "fighter_reward")
	protected List<AchievementRewards> fighterReward;
	@XmlElement(name = "knight_reward")
	protected List<AchievementRewards> knightReward;
	@XmlElement(name = "ranger_reward")
	protected List<AchievementRewards> rangerReward;
	@XmlElement(name = "assassin_reward")
	protected List<AchievementRewards> assassinReward;
	@XmlElement(name = "wizard_reward")
	protected List<AchievementRewards> wizardReward;
	@XmlElement(name = "elementalist_reward")
	protected List<AchievementRewards> elementalistReward;
	@XmlElement(name = "priest_reward")
	protected List<AchievementRewards> priestReward;
	@XmlElement(name = "chanter_reward")
	protected List<AchievementRewards> chanterReward;
	@XmlElement(name = "gunner_reward")
	protected List<AchievementRewards> gunnerReward;
	@XmlElement(name = "rider_reward")
	protected List<AchievementRewards> riderReward;
	@XmlElement(name = "bard_reward")
	protected List<AchievementRewards> bardReward;
	@XmlAttribute(name = "id", required = true)
	protected int id;
	@XmlAttribute(name = "title_en")
	protected String title_en = StringUtils.EMPTY;
	@XmlAttribute(name = "title_ru")
	protected String title_ru = StringUtils.EMPTY;
	@XmlAttribute(name = "nameId")
	protected Integer nameId;
	@XmlAttribute(name = "minlevel_permitted")
	protected int minlevelPermitted;
	@XmlAttribute(name = "maxlevel_permitted")
	protected int maxlevelPermitted;
	@XmlAttribute(name = "rank")
	private int rank;
	@XmlAttribute(name = "race_permitted")
	protected Race racePermitted;
	@XmlAttribute(name = "timer")
	protected Boolean timer;
	@XmlAttribute(name = "category")
	protected AchievementCategory category;
	@XmlAttribute(name = "extra_category")
	protected AchievementExtraCategory extraCategory;
	@XmlAttribute(name = "target")
	private AchievementTarget target = AchievementTarget.NONE;
	@XmlAttribute
	private boolean restricted = false;

	public AchievementTemplate() {
		rewards = new ArrayList<AchievementRewards>(0);
		startConds = new ArrayList<XMLStartCondition>(0);
		classPermitted = new ArrayList<PlayerClass>(0);
		fighterReward = new ArrayList<AchievementRewards>(0);
		knightReward = new ArrayList<AchievementRewards>(0);
		rangerReward = new ArrayList<AchievementRewards>(0);
		assassinReward = new ArrayList<AchievementRewards>(0);
		wizardReward = new ArrayList<AchievementRewards>(0);
		elementalistReward = new ArrayList<AchievementRewards>(0);
		priestReward = new ArrayList<AchievementRewards>(0);
		chanterReward = new ArrayList<AchievementRewards>(0);
		gunnerReward = new ArrayList<AchievementRewards>(0);
		bardReward = new ArrayList<AchievementRewards>(0);
		riderReward = new ArrayList<AchievementRewards>(0);
	}

	public List<AchievementRewards> getRewards() {
		return rewards;
	}

	public List<XMLStartCondition> getXMLStartConditions() {
		return startConds;
	}

	public int getRequiredConditionCount() {
		if (getXMLStartConditions().isEmpty())
			return 0;
		int optionalCount = 0;
		int mandatoryCount = 0;
		for (XMLStartCondition cond : startConds) {
			if (cond.isOptional())
				optionalCount++;
			else
				mandatoryCount++;
		}

		int result = Math.min(1, optionalCount) + mandatoryCount;

		return result;
	}

	public List<PlayerClass> getClassPermitted() {
		return classPermitted;
	}

	/**
	 * Gets the value of the genderPermitted property.
	 *
	 * @return possible object is {@link Gender }
	 */
	public Gender getGenderPermitted() {
		return genderPermitted;
	}

	public List<AchievementRewards> getFighterSelectableReward() {
		return fighterReward;
	}

	public List<AchievementRewards> getKnightSelectableReward() {
		return knightReward;
	}

	public List<AchievementRewards> getRangerSelectableReward() {
		return rangerReward;
	}

	public List<AchievementRewards> getAssassinSelectableReward() {
		return assassinReward;
	}

	public List<AchievementRewards> getWizardSelectableReward() {
		return wizardReward;
	}

	public List<AchievementRewards> getElementalistSelectableReward() {
		return elementalistReward;
	}

	public List<AchievementRewards> getPriestSelectableReward() {
		return priestReward;
	}

	public List<AchievementRewards> getChanterSelectableReward() {
		return chanterReward;
	}

	public List<AchievementRewards> getGunnerSelectableReward() {
		return gunnerReward;
	}

	public List<AchievementRewards> getBardSelectableReward() {
		return bardReward;
	}

	public List<AchievementRewards> getRiderSelectableReward() {
		return riderReward;
	}

	public List<AchievementRewards> getSelectableRewardByClass(PlayerClass playerClass) {
		switch (playerClass) {
			case ASSASSIN: {
				return assassinReward;
			}
			case CHANTER: {
				return chanterReward;
			}
			case CLERIC: {
				return priestReward;
			}
			case GLADIATOR: {
				return fighterReward;
			}
			case RANGER: {
				return rangerReward;
			}
			case SORCERER: {
				return wizardReward;
			}
			case SPIRIT_MASTER: {
				return elementalistReward;
			}
			case TEMPLAR: {
				return knightReward;
			}
		}
		return new ArrayList<AchievementRewards>();
	}

	public int getId() {
		return id;
	}

	public String getTitleEN() {
		return title_en;
	}

	public String getTitleRU() {
		return title_ru;
	}

	/**
	 * Gets the value of the nameId property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getNameId() {
		return nameId;
	}

	/**
	 * Gets the value of the minlevelPermitted property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getMinlevelPermitted() {
		return minlevelPermitted;
	}

	public int getMaxlevelPermitted() {
		return maxlevelPermitted;
	}

	public int getRequiredRank() {
		return rank;
	}

	/**
	 * Gets the value of the racePermitted property.
	 *
	 * @return possible object is {@link Race }
	 */
	public Race getRacePermitted() {
		return racePermitted;
	}

	/**
	 * Gets the value of the timer property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public boolean isTimer() {
		if (timer == null) {
			return false;
		}
		else {
			return timer;
		}
	}

	public AchievementCategory getCategory() {
		if (category == null)
			category = AchievementCategory.NONE;
		return category;
	}

	public AchievementExtraCategory getExtraCategory() {
		if (extraCategory == null)
			extraCategory = AchievementExtraCategory.NONE;
		return extraCategory;
	}

	public AchievementTarget getTarget() {
		return target;
	}

	/**
	 * @return the restricted, in client has any bm_restrict_category
	 */
	public boolean isRestricted() {
		return restricted;
	}

}
