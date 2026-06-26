/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.npc;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 * @author Rolandas
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TalkInfo")
public class TalkInfo {

	@XmlAttribute(name = "distance")
	private int talkDistance = 2;

	@XmlAttribute(name = "delay")
	private int talkDelay;

	@XmlAttribute(name = "is_dialog")
	private boolean hasDialog;

	@XmlAttribute(name = "func_dialogs")
	private List<Integer> funcDialogIds;

	@XmlAttribute(name = "subdialog_type")
	private SubDialogType subDialogType = SubDialogType.ALL_ALLOWED;

	@XmlAttribute(name = "subdialog_value")
	private Integer subDialogValue;

	@XmlAttribute(name = "can_talk_invisible")
	private boolean canTalkInvisible = true;

	/**
	 * @return the talkDistance
	 */
	public int getDistance() {
		return talkDistance;
	}

	/**
	 * @return the talk_delay
	 */
	public int getDelay() {
		return talkDelay;
	}

	/**
	 * @return the hasDialog
	 */
	public boolean isDialogNpc() {
		return hasDialog;
	}

	public List<Integer> getFuncDialogIds() {
		return funcDialogIds;
	}

	/**
	 * @return the subDialogType
	 */
	public SubDialogType getSubDialogType() {
		return subDialogType;
	}

	/**
	 * @return the subDialogValue
	 */
	public Integer getSubDialogValue() {
		return subDialogValue;
	}

	/**
	 * @return the canTalkInvisible
	 */
	public boolean isCanTalkInvisible() {
		return canTalkInvisible;
	}

}
