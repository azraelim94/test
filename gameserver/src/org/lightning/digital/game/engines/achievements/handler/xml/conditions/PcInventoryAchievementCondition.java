package org.lightning.digital.game.engines.achievements.handler.xml.conditions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PcInventoryAchievementCondition")
public class PcInventoryAchievementCondition extends AchievementCondition {

	@XmlAttribute(name = "item_id", required = true)
	protected int itemId;
	@XmlAttribute(required = true)
	protected long count;

	/**
	 * Gets the value of the itemId property.
	 *
	 * @return
	 */
	public int getItemId() {
		return itemId;
	}

	/**
	 * Gets the value of the count property.
	 * @return 
	 */
	public long getCount() {
		return count;
	}

	@Override
	public boolean doCheck(AchievementEnv env) {
		Player player = env.getPlayer();
		long itemCount = player.getInventory().getItemCountByItemId(itemId);
		switch (getOp()) {
			case EQUAL:
				return itemCount == count;
			case GREATER:
				return itemCount > count;
			case GREATER_EQUAL:
				return itemCount >= count;
			case LESSER:
				return itemCount < count;
			case LESSER_EQUAL:
				return itemCount <= count;
			case NOT_EQUAL:
				return itemCount != count;
			default:
				return false;
		}
	}

}
