package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author Ritsu
 *
 */
@QuestID(30154)
public class _30154FleshtoStone extends QuestHandler 
{

	private final static int	questId	= 30154;

	public _30154FleshtoStone()
	{
		super(questId);
	}

	@Override
	public void register()
	{
		qe.registerQuestNpc(799234).addOnQuestStart(questId); 
		qe.registerQuestNpc(799234).addOnTalkEvent(questId); 
		qe.registerQuestNpc(204433).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env)
	{
		final Player player = env.getPlayer();
		int targetId = env.getTargetId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		
		if(qs == null || qs.getStatus() == QuestStatus.NONE){
			if (targetId == 799234){
			if(dialog == DialogAction.QUEST_SELECT)
				return sendQuestDialog(env, 1011);
			else
				return sendQuestStartDialog(env);
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 799234)
				return sendQuestEndDialog(env);
		}
		else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 204433){
				switch (dialog){
					case QUEST_SELECT:
						if (var == 0)
							return sendQuestDialog(env, 1352);
					case SETPRO1:
						if(var == 0)
							return defaultCloseDialog(env, 0, 1);
				}
			}
			if (targetId == 799234){
				switch (dialog){
					case QUEST_SELECT:
						if (var == 1)
							return sendQuestDialog(env, 2375);
					case SELECT_QUEST_REWARD:
						if (var == 1)
							return defaultCloseDialog(env, 1, 1, true, true);
				}
			}
		}
		return false;
	}
}
