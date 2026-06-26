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
package org.lightning.digital.game.handlers.ai.world.kaldor;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author Ritsu
 */
@AIName("anohas_sword")
public class AnohasSwordAI2 extends NpcAI2 {

	@Override
	protected void handleDialogStart(Player player) {
		int siegeId = SiegeService.getInstance().getFortress(7011).getLegionId();

		int legionId = player.isLegionMember() ? player.getLegion().getLegionId() : -1;
		if (legionId == siegeId && player.getLegionMember().isBrigadeGeneral()) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 10));
		} else
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (dialogId == DialogAction.SETPRO1.id()) {
			if (player.getInventory().decreaseByItemId(185000215, 1)) {
				World.getInstance().doOnAllPlayers((Player) -> {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1402584)); // Spawn in 30 minutes
				});
				ThreadPoolManager.getInstance().schedule(() -> {

					spawn(855263, 791.38214f, 488.93655f, 143.47517f, (byte) 0); // spawn Berserk Anoha
					World.getInstance().doOnAllPlayers((Player) -> {
						PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1402503)); // Msg Anoha has
																								// spawned
						despawn(getOwner().getNpcId());
						int race = Player.getRace().getRaceId();
						switch (race) {
						case 0:
							if (SiegeService.getInstance().getFortress(7011).getRace().getRaceId() == Player.getRace()
									.getRaceId()) {
								final QuestState qs = Player.getQuestStateList().getQuestState(13817);
								QuestEnv env = new QuestEnv(null, Player, 13817, 0);
								if (qs == null || qs.getStatus() == QuestStatus.NONE)
									QuestService.startQuest(env, QuestStatus.START);
							} else {
								final QuestState qs = Player.getQuestStateList().getQuestState(13818);
								QuestEnv env = new QuestEnv(null, Player, 13818, 0);
								if (qs == null || qs.getStatus() == QuestStatus.NONE)
									QuestService.startQuest(env, QuestStatus.START);
							}
							break;
						case 1:
							if (SiegeService.getInstance().getFortress(7011).getRace().getRaceId() == Player.getRace()
									.getRaceId()) {
								final QuestState qs = Player.getQuestStateList().getQuestState(13817);
								QuestEnv env = new QuestEnv(null, Player, 23817, 0);
								if (qs == null || qs.getStatus() == QuestStatus.NONE)
									QuestService.startQuest(env, QuestStatus.START);
							} else {
								final QuestState qs = Player.getQuestStateList().getQuestState(23818);
								QuestEnv env = new QuestEnv(null, Player, 23818, 0);
								if (qs == null || qs.getStatus() == QuestStatus.NONE)
									QuestService.startQuest(env, QuestStatus.START);
							}
							break;
						}
					});
				}, 1800000);
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 2375));
			} else
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 27));
		}
		return true;
	}

	private void despawn(int npcId) {
		for (Npc npc : getPosition().getWorldMapInstance().getNpcs(npcId)) {
			npc.getController().onDelete();
		}
	}
}
