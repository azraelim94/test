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
@QuestID(30550)
public class _30550MomentOfCrisis extends QuestHandler
{
	private final static int questId=30550;
	public _30550MomentOfCrisis()
	{
		super(questId);
	}
	@Override
	public void register()
	{
		qe.registerQuestNpc(804723).addOnQuestStart(questId); //Skafir
		qe.registerQuestNpc(804723).addOnTalkEvent(questId);
		qe.registerQuestNpc(805156).addOnTalkEvent(questId); //Maios
		qe.registerQuestNpc(799592).addOnTalkEvent(questId); //Oreitia
	}
	@Override
	public boolean onDialogEvent(QuestEnv env)
	{
		Player player=env.getPlayer();
		QuestState qs=player.getQuestStateList().getQuestState(questId);
		int targetId=env.getTargetId();
		DialogAction dialog=env.getDialog();
		if(qs==null || qs.getStatus() ==QuestStatus.NONE || qs.canRepeat())
		{
			if(targetId==804723)
			{
				switch(dialog)
				{
					case QUEST_SELECT:
						return sendQuestDialog(env,1011);
					default:
						return sendQuestStartDialog(env);
				}
			}
		}
		else if(qs != null && qs.getStatus() == QuestStatus.START)
		{
			int var=qs.getQuestVarById(0);
			switch(targetId)
			{

				case 805156:
				{
					switch(dialog)
					{
						case QUEST_SELECT:
							return sendQuestDialog(env,1352);
						case SETPRO1:
						{
							return  defaultCloseDialog(env,0,1);
						}
					}
				}
				case 799592:
				{
					switch(dialog)
					{
						case QUEST_SELECT:
							return sendQuestDialog(env,2375);
						case SELECT_QUEST_REWARD:
						{
							if(var ==1)
							{
								qs.setStatus(QuestStatus.REWARD);
								updateQuestStatus(env);
								return sendQuestDialog(env,5);
							}
						}
					}
				}
			}

		}
		else if(qs != null && qs.getStatus() ==QuestStatus.REWARD)
		{
			switch(targetId)
			{
				case 799592:
				{
					return sendQuestEndDialog(env);
				}
			}
		}
		return false;
	}
}
