/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.quests.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.handler.templates.ItemCollecting;

/**
 * @author MrPoke
 * @modified Rolandas
 * @Modified Majka (2015.07.13) -	Added the attributes check_ok_dialog_id, check_fail_dialog_id to manage
 *																the new collecting quests in Cygnea, Enshar with quest script template.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ItemCollectingData")
public class ItemCollectingData extends XMLQuest {

	@XmlAttribute(name = "start_npc_ids", required = true)
	protected List<Integer> startNpcIds;

	@XmlAttribute(name = "end_npc_ids")
	protected List<Integer> endNpcIds;
	
	@XmlAttribute(name = "next_npc_id", required = true)
	protected int nextNpcId;
	
	@XmlAttribute(name = "start_dialog_id")
	protected int startDialogId;
	
	@XmlAttribute(name = "start_dialog_id2")
	protected int startDialogId2;
	
	@XmlAttribute(name = "check_ok_dialog_id")
	protected int checkOkDialogId;
	
	@XmlAttribute(name = "check_fail_dialog_id")
	protected int checkFailDialogId;
	
	@Override
	public void register(QuestEngine questEngine) {
		ItemCollecting template = new ItemCollecting(id, startNpcIds, nextNpcId, endNpcIds, questMovie, startDialogId, startDialogId2, checkOkDialogId, checkFailDialogId);
		questEngine.addQuestHandler(template);
	}

}
