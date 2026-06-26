package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Ritsu
 *
 */
@QuestID(30155)
public class _30155StonetoFlesh extends QuestHandler 
{

	private final static int	questId	= 30155;

	public _30155StonetoFlesh()
	{
		super(questId);
	}

	@Override
	public void register()
	{
		qe.registerQuestNpc(799234).addOnQuestStart(questId); 
		qe.registerQuestNpc(799234).addOnTalkEvent(questId); 
		qe.registerQuestNpc(204433).addOnTalkEvent(questId); 
		qe.registerQuestNpc(204304).addOnTalkEvent(questId); 
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();

		int targetId = env.getTargetId();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 799234){
				if (dialog == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 1011);
				}
				else
					return sendQuestStartDialog(env);
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) {
			int var = qs.getQuestVarById(0);
			if (targetId == 204304){
				if (var == 3)
					return sendQuestEndDialog(env);	
			}
			else if (targetId == 799234){
				switch (dialog){
					case SELECTED_QUEST_NOREWARD:
						if (var == 2){
							QuestService.finishQuest(env, qs.getQuestVars().getQuestVars()-2);
							PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(env.getVisibleObject().getObjectId(), 10));
							return true;
						}
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 799234) {
				switch (dialog){
					case QUEST_SELECT:
						if (var == 1)
							return sendQuestDialog(env, 1693);
					case SETPRO2:
						if (var == 1){
							changeQuestStep(env, 1, 2, false);
							return sendQuestDialog(env, 2375);
						}
					case SELECT_QUEST_REWARD:
						if (var == 2){
							removeQuestItem(env, 182209252, 1);
							qs.setStatus(QuestStatus.REWARD);
							updateQuestStatus(env);
							return sendQuestDialog(env, 6);
						}
				}
			}
			else if (targetId == 204433) {
				switch (dialog){
					case QUEST_SELECT:
						if (var == 0)
							return sendQuestDialog(env, 1352);
					case SETPRO1:
						if (var == 0)
							return defaultCloseDialog(env, 0, 1, false, false, 182209252, 1, 0, 0);
				}
			}
			else if (targetId == 204304) {
				switch (dialog){
					case QUEST_SELECT:
						if (var == 1)
							return sendQuestDialog(env, 2034);
					case SETPRO3:
						if (var == 1)
							changeQuestStep(env, 1, 3, false);
							return sendQuestDialog(env, 2375);
					case SELECT_QUEST_REWARD:
						if (var == 3){
							removeQuestItem(env, 182209252, 1);
							qs.setStatus(QuestStatus.REWARD);
							updateQuestStatus(env);
						}
				}
			}
		}
		return false;
	}
}
