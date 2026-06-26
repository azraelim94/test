package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementItem")
public class AchievementItem {

	@XmlAttribute(name = "var")
	protected int var = 0;
	@XmlAttribute(name = "id", required = true)
	protected int itemId;
	@XmlAttribute(name = "count", required = true)
	protected long count;

	public int getVar() {
		return var;
	}

	public int getId() {
		return itemId;
	}

	public long getCount() {
		return count;
	}

}
