/*
 * Sacred Image v4.9
 */
package org.lightning.digital.game.handlers.ai.instances.idgelDome;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author Dision
 */
@AIName("sacred_image")
public class SacredImageAI2 extends AggressiveNpcAI2 {
	
//	private Future<?> timerBless;
	private boolean isTry = false;
	
	@Override
	protected void handleSpawned() {
		skillTaskBless();
		super.handleSpawned();
	}
	
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
	}

    @Override
    protected void handleCreatureSee(Creature creature) {
    	if (!isTry)
    		checkDistance(creature);
    }

    @Override
    protected void handleCreatureMoved(Creature creature) {
    	if (!isTry)
    		checkDistance(creature);
    }

	private void checkDistance(Creature creature) {
		isTry = true;
		
		if (creature instanceof Player) {
			int effectId = 0;
			int ownerId = getOwner().getNpcId();
			Player player = (Player) creature;
			switch (ownerId) {
				case 258280: // L
				case 233529:
				case 258313:
				case 297076:
				case 702300:
				case 883950:
				case 883951:
				case 883952:
				case 805885:
				case 805920:
					effectId = 20373;
					if (!player.getEventSettings().getEventTeam().equals(EventTeam.GREEN)) {
						if (MathUtil.isIn3dRangeLimited(getOwner(), creature, 0, 25))
							skillTargetObject(getOwner(), player, effectId);
					}
					break;
				case 258281: // D
				case 233509:
				case 258314:
				case 297077:
				case 702301:
				case 883953:
				case 883954:
				case 883955:
				case 805884:
				case 805919:
					effectId = 20374;
					if (!player.getEventSettings().getEventTeam().equals(EventTeam.BLUE)) {
						if (MathUtil.isIn3dRangeLimited(getOwner(), creature, 0, 25))
							skillTargetObject(getOwner(), player, effectId);
					}
					break;
			}
		}
		
		if (isTry) {
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					isTry = false;
				}
			}, 15000);
		}
	}
    
	private void skill(int npc, int skillId) {
		if (getOwner().getNpcId() == npc)
			skillTargetObject(getOwner(), getOwner(), skillId);
	}
    
    private void skillTaskBless() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				skill(883950, 22783); 
				skill(883951, 22783); 
				skill(883952, 22783); 
				skill(883953, 22783); 
				skill(883954, 22783); 
				skill(883955, 22783); 
			}
		}, 1500, 10 * 60000);
	}
    
//    private void cancelTask() {
//		if (timerBless != null && !timerBless.isCancelled()) {
//			timerBless.cancel(true);
//		}
//	}
    
	public boolean isLevelObject(int npcId) {
		if (npcId >= 883912 && npcId <= 883921)
			return true;
		else if (npcId >= 883931 && npcId <= 883940)
			return true;
		
		return false;
	}
    
    @Override
	protected void handleDespawned() {
		super.handleDespawned();
	}

//	@Override
//	protected void handleDied() {	
//		cancelTask();
//		
//		try {
//			getNpcs().stream().filter(npc -> MathUtil.isIn3dRangeLimited(getOwner(), npc, 0, 20)).forEach(npc -> {
//				if (isLevelObject(npc.getNpcId()))
//					npc.getEffectController().removeAllEffects();
//			});
//		}
//		catch (Exception e) {}
//
//		try {
//			AionObject winner = getAggroList().getMostDamage();
//			// Base capture
//			int baseId = getOwner().getSpawn().getCaptureId();		
//			SpawnHandlerType handler = getOwner().getSpawn().getHandlerType();
//			if ((baseId != 0) && (handler == SpawnHandlerType.LANDING_BOSS)) {
//				Base<?> base = BaseService.getInstance().getActiveBase(baseId);
//				if (winner instanceof Creature) {
//					Creature kill = (Creature) winner;
//					if (kill.getRace().isPlayerRace()) {
//						base.setRace(kill.getRace());
//						LandingService.getInstance().calculateKillInfluence(kill, getOwner()); // Landing inf Kill v4.9
//					}
//				}
//				else if (winner instanceof TemporaryPlayerTeam) {
//					TemporaryPlayerTeam<?> team = (TemporaryPlayerTeam<?>) winner;
//					if (team != null && team.getRace().isPlayerRace()) {
//						base.setRace(team.getRace());
//						LandingService.getInstance().calculateKillInfluence(team.getLeaderObject(), getOwner()); // Landing inf Kill v4.9
//					}
//				}
//				else {
//					base.setRace(Race.NPC);
//				}
//				BaseService.getInstance().capture(baseId, base.getRace());
//			}
//		}
//		catch (Exception e) {}
//		
//		super.handleDied();
//	}
    
}
