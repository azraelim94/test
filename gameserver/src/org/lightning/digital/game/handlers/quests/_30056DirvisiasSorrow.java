package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @author Ritsu
 *
 */
@QuestID(30056)
public class _30056DirvisiasSorrow extends QuestHandler {

	private final static int questId = 30056;

	public _30056DirvisiasSorrow() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(798929).addOnQuestStart(questId); // Gellius
		qe.registerQuestNpc(798929).addOnTalkEvent(questId); // Gellius
		qe.registerQuestNpc(203901).addOnTalkEvent(questId); // Telemachus
		qe.registerQuestNpc(700569).addOnTalkEvent(questId); // Statue Dirvisia
		qe.registerQuestNpc(799034).addOnTalkEvent(questId); // Dirvisia
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		int targetId = env.getTargetId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();

		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 798929) {
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 1011);
				else if (dialog == DialogAction.QUEST_ACCEPT_1) {
					if (!giveQuestItem(env, 182209223, 1))
						return true;
					return sendQuestStartDialog(env);
				} else
					return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 203901) {
				switch (dialog) {
				case USE_OBJECT:
					return sendQuestDialog(env, 2375);
				case SELECT_QUEST_REWARD:
					removeQuestItem(env, 182209224, 1);
					return sendQuestDialog(env, 5);
				default:
					return sendQuestEndDialog(env);
				}
			}
		} else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 700569) {
				switch (dialog) {
				case USE_OBJECT:
					if (var == 0) {
						QuestService.addNewSpawn(600010000, player.getInstanceId(), 799034, 555.8842f, 307.8092f,
								310.24997f, (byte) 0);
						return useQuestObject(env, 0, 0, false, 0, 0, 0, 182209223, 1);
					}
				}
			}
			if (targetId == 799034) {
				switch (dialog) {
				case QUEST_SELECT:
					if (var == 0) {
						return sendQuestDialog(env, 1352);
					}
				case SETPRO1:
					if (var == 0) {
						defaultCloseDialog(env, 0, 0, true, false);
						final Npc npc = (Npc) env.getVisibleObject();
						ThreadPoolManager.getInstance().schedule(() -> {
							npc.getController().onDelete();
						}, 400);
						return true;
					}
				}
			}
		}
		return false;
	}
}
