package org.lightning.digital.game.model.templates.achievement;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementRewards")
public class AchievementRewards {

	@XmlAttribute(name = "selectable_count")
	protected int selectableCount;
	@XmlElement(name = "introducion_en")
	protected String introducion_en = StringUtils.EMPTY;
	@XmlElement(name = "introducion_ru")
	protected String introducion_ru = StringUtils.EMPTY;
	@XmlElement(name = "questions_en")
	protected String questions_en = StringUtils.EMPTY;
	@XmlElement(name = "questions_ru")
	protected String questions_ru = StringUtils.EMPTY;
	@XmlElement(name = "reward_item")
	protected List<RewardItem> rewardItem;
	@XmlAttribute
	protected Integer gold = 0;
	@XmlAttribute
	protected Integer exp = 0;
	@XmlAttribute
	protected Integer score = 0;
	@XmlAttribute(name = "ap")
	protected Integer abyssPoints = 0;
	@XmlAttribute(name = "dp")
	protected Integer divinePoints = 0;
	@XmlAttribute(name = "gp")
	protected Integer gloryPoints = 0;
	@XmlAttribute(name = "toll")
	protected Integer toll = 0;
	@XmlAttribute
	protected Integer title;

	@XmlAttribute
	protected List<Integer> icheck;
	@XmlAttribute
	protected List<Integer> ccheck;

	public int getSelectableCount() {
		return selectableCount;
	}

	/**
	 * @return the eng message
	 */
	public String getIntroducionEN() {
		return introducion_en;
	}

	/**
	 * @return the rus message
	 */
	public String getIntroducionRU() {
		return introducion_ru;
	}

	/**
	 * @return the eng questions
	 */
	public List<String> getQuestionsEN() {
		List<String> questions = new ArrayList<String>();
		for (String data : questions_en.split(";")) {
			if ("".equals(data))
				break;
			questions.add(data);
		}
		return questions;
	}

	public List<String> getQuestionsRU() {
		List<String> questions = new ArrayList<String>();
		for (String data : questions_ru.split(";")) {
			if ("".equals(data))
				break;
			questions.add(data);
		}
		return questions;
	}

	public List<RewardItem> getRewardItems() {
		if (rewardItem == null) {
			rewardItem = new ArrayList<RewardItem>();
		}
		return this.rewardItem;
	}

	/**
	 * Gets the value of the gold property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getGold() {
		return gold;
	}

	/**
	 * Gets the value of the exp property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getExp() {
		return exp;
	}

	/**
	 * Gets the value of the score property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getScore() {
		return score;
	}

	/**
	 * Gets the value of the abyssPoints property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getAp() {
		return abyssPoints;
	}

	/**
	 * Gets the value of the divinePoints property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getDp() {
		return divinePoints;
	}

	/**
	 * Gets the value of the gloryPoints property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getGp() {
		return gloryPoints;
	}

	public Integer getToll() {
		return toll;
	}

	/**
	 * Gets the value of the title property.
	 *
	 * @return possible object is {@link Integer }
	 */
	public Integer getTitle() {
		return title;
	}

	public List<Integer> getCollectItemChecks() {
		if (ccheck == null)
			ccheck = new ArrayList<Integer>();
		return this.ccheck;
	}

	public List<Integer> getInventoryItemChecks() {
		if (icheck == null)
			icheck = new ArrayList<Integer>();
		return this.icheck;
	}

}
