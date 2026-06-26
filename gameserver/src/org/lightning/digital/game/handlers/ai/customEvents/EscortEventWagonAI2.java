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
package org.lightning.digital.game.handlers.ai.customEvents;

import java.util.concurrent.Future;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.templates.walker.RouteStep;
import org.lightning.digital.game.model.templates.walker.WalkerTemplate;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.utils.MathUtil;


/**
 * @author ViAl
 *
 */
@AIName("escort_event_wagon")
public class EscortEventWagonAI2 extends GeneralNpcAI2 {

	private static final int FINISH_OFFSET = 10;
	private Npc flag;
	private Future<?> markerTask;
	
	@Override
	protected void handleMoveArrived() {
		super.handleMoveArrived();
		WalkerTemplate template = DataManager.WALKER_DATA.getWalkerTemplate(getOwner().getSpawn().getWalkerId());
		RouteStep lastStep = template.getRouteSteps().get(template.getRouteSteps().size() - 1);
		boolean isLast = MathUtil.getDistance(getOwner(), lastStep.getX(), lastStep.getY(), lastStep.getZ()) <= FINISH_OFFSET;
		if(isLast) {
			getOwner().getController().onDelete();
			WorldActionService.getInstance().onEvent(getOwner(), 1);
		}
	}
	
//	@Override
//	public int modifyDamage(Creature creature, int damage) {
//		if (creature instanceof Player) {
//			Player player = (Player) creature;
//			if (player.getEffectController().hasAbnormalEffect(21924))
//				return Rnd.get(5);
//		}
//		return 1;
//	}
	
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		flag = (Npc)spawn(831978, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
		markerTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			 if (flag != null)
				 flag.getController().onDelete();
			 flag = (Npc)spawn(831978, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
		}, 0, 30000);
	}
	
	@Override
	public boolean canThink() {
		return false;
	}
	
	@Override
	protected void handleDeactivate() {

	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelTask();
		if (flag != null)
			flag.getController().onDelete();
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		cancelTask();
		if (flag != null)
			flag.getController().onDelete();
	}
	
	private void cancelTask() {
		if (markerTask != null && !markerTask.isCancelled()) {
			markerTask.cancel(true);
		}
	}
	
	@Override
	public AIAnswer ask(AIQuestion question) {
		switch (question) {
			case CAN_RESIST_ABNORMAL:
				return AIAnswers.POSITIVE;
			default:
				return AIAnswers.NEGATIVE;
		}
	}

}
