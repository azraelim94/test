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
package org.lightning.digital.game.handlers.zones;

import org.lightning.digital.game.controllers.observer.AbstractQuestZoneObserver;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.zone.handler.QuestZoneHandler;
import org.lightning.digital.game.engines.zone.handler.ZoneNameAnnotation;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.zone.ZoneTemplate;

/**
 * @author Rolandas
 */
@ZoneNameAnnotation(
	value = "LF1A_SENSORYAREA_Q1012_2_206005_4_210030000 LF1A_SENSORYAREA_Q1012_3_206006_6_210030000 LF1A_SENSORYAREA_Q1012_1_206004_8_210030000",
	questId = 1012)
public class _1012SensoryArea extends QuestZoneHandler {

	public AbstractQuestZoneObserver createObserver(Player player, ZoneTemplate zoneTemplate) {
		return new AbstractQuestZoneObserver(player, zoneTemplate) {

			@Override
			public void onMoved(float distanceScouted, float distanceToCenter, int steps, long timeSpent) {
				// Another way to do the same is like this:
				//
				// QuestEngine.getInstance().onEnterZone(new QuestEnv(null, player, questId, 0), observedZone.getName());
				//
				// In this case, it will be handled inside the quest script. But you need to register
				// each zone in the quest script. For scouting you may save distance, time and send the event back
				// to the QuestEngine when the criteria are met. It will work like a delayed onEnterZone event.
				final QuestState qs = player.getQuestStateList().getQuestState(questId);
				if (qs == null || qs.getQuestVars().getQuestVars() != 1)
					return;
				qs.setQuestVarById(0, 2); // 2
				sendUpdatePacket(new QuestEnv(null, player, questId, 0));
			}
		};
	}

}
