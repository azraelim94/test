package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;


/**
 * @author Romanz
 *
 */
@QuestID(30500)
public class _30500Desperation extends QuestHandler{

	private static final int questId = 30500;

	public _30500Desperation() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(804876).addOnQuestStart(questId);
		qe.registerQuestNpc(804876).addOnTalkEvent(questId);
		qe.registerQuestNpc(804879).addOnTalkEvent(questId);
		qe.registerQuestNpc(799592).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();

		if (qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
			if (targetId == 804876) {
				switch (dialog) {
					case QUEST_SELECT:{
						return sendQuestDialog(env, 1011);
					}
					default:
						return sendQuestStartDialog(env);
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.START) {
			if (targetId == 804879) {
				switch (dialog) {
					case QUEST_SELECT:{
						return sendQuestDialog(env, 1352);
					}
					case SETPRO1:{
						changeQuestStep(env, 0, 1, false);
						return closeDialogWindow(env);
					}
				}
			}
			else if(targetId == 799592){
				switch (dialog) {
					case QUEST_SELECT:{
						return sendQuestDialog(env, 2375);
					}
					case SELECT_QUEST_REWARD:{
						changeQuestStep(env, 1, 1, true);
						return closeDialogWindow(env);
					}
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.REWARD) {
			if(targetId == 799592){
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}
