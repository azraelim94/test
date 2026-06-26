/*
 * M.O.G. Devs Team
 * www.mmorpg-onlinegames.ru
 * Teg's {/aiononline, /eveonline}
 */
package org.lightning.digital.game.engines.ai.handler;

import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.stats.NpcStatsTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.math.Vector3f;

/**
 * @author Dision
 */
public class RunningOffRunnable implements Runnable {
	
	private Npc owner;
	private Creature creature;
	private boolean delayRun = false;
	private boolean isRange = false;
	
	public RunningOffRunnable(Npc owner, Creature creature, boolean isRange) {
		this.owner = owner;
		this.creature = creature;
		this.isRange = isRange;
	}
	
	@Override
	public void run() {
		NpcTemplate template = owner.getObjectTemplate();
		NpcStatsTemplate nst = owner.getObjectTemplate().getStatsTemplate();
		int npcRange = template.getAttackRange();
				
		if ((npcRange >= 10) && (nst.getRunSpeed() != 0) && (nst.getWalkSpeed() != 0))
			controlWalk(owner, creature);
		else {
			if (isRange)
				controlWalk(owner, creature);
		}
	}
	
	private void controlWalk(Npc owner, Creature creature) {
		if (creature instanceof Player) {
			int walkRange = 5;
			int direction = 0;
			if (MathUtil.isIn3dRange(owner, creature, walkRange)) {
				if (!delayRun) {
					delayRun = true;
					// Msg
					if (owner.getTarget() != null && owner.getTarget() instanceof Player)
						PacketSendUtility.sendPacket((Player) owner.getTarget(), SM_SYSTEM_MESSAGE.STR_UI_COMBAT_NPC_FLEE(owner.getObjectTemplate().getName()));
					
					double radian = Math.toRadians(MathUtil.convertHeadingToDegree(owner.getHeading()));
			        float nextX = (float) (Math.cos(Math.PI * direction + radian) * walkRange);
			        float nextY = (float) (Math.sin(Math.PI * direction + radian) * walkRange);
			        byte intentions = (byte) (CollisionIntention.PHYSICAL.getId() | CollisionIntention.DOOR.getId());
			        final Vector3f closestCollision = GeoEngine.getInstance().getClosestCollision(owner, owner.getX() + nextX, owner.getY() + nextY, owner.getZ(), false, intentions);				
					
			        ((AbstractAI) owner.getAi2()).setStateIfNot(AIState.WALKING);
			        owner.setState(1);
			        owner.getMoveController().moveToPoint(closestCollision.getX(), closestCollision.getY(), closestCollision.getZ());
					PacketSendUtility.broadcastPacket(owner, new SM_EMOTION(owner, EmotionType.START_EMOTE2, 0, owner.getObjectId()));

					ThreadPoolManager.getInstance().schedule(new Runnable() {

						@Override
						public void run() {
							((NpcAI2) owner.getAi2()).startAttack();
							delayRun = false;
						}
					}, 5000);
				}
			}
		}
	}

}
