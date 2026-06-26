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
package org.lightning.digital.game.engines.instance.handler;

import java.util.Map;

import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.StageList;
import org.lightning.digital.game.model.instance.StageType;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 */
public class GeneralInstanceHandler implements InstanceHandler {

	protected final long creationTime;
	protected WorldMapInstance instance;
	protected int instanceId;
	protected Integer mapId;
	protected Map<Integer, StaticDoor> doors;
	protected boolean isInstanceDestroyed = false;

	public GeneralInstanceHandler() {
		creationTime = System.currentTimeMillis();
	}

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		this.instance = instance;
		this.instanceId = instance.getInstanceId();
		this.mapId = instance.getMapId();
		this.doors = instance.getDoors();
	}

	@Override
	public void onInstanceDestroy() {
		this.doors.clear();
	}

	@Override
	public void onPlayerLogin(Player player) {
	}

	@Override
	public void onPlayerLogOut(Player player) {
	}

	@Override
	public void onEnterInstance(Player player) {
	}

	@Override
	public void onLeaveInstance(Player player) {
	}

	@Override
	public void onOpenDoor(int door) {
	}

	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
	}
	
	@Override
	public void onEnterZone(Npc npc, ZoneInstance zone) {
	}

	@Override
	public void onLeaveZone(Player player, ZoneInstance zone) {
	}

	@Override
	public void onPlayMovieEnd(Player player, int movieId) {
	}

	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading, int staticId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		template.setStaticId(staticId);
		return SpawnEngine.spawnObject(template, instanceId);
	}
	
	protected VisibleObject spawnAndSetReaspawn(int npcId, float x, float y, float z, byte heading, int respawnTime) {
		SpawnTemplate template = SpawnEngine.addNewSpawn(mapId, npcId, x, y, z, heading, respawnTime);
		return SpawnEngine.spawnObject(template, instanceId);
	}
	
	protected Npc getNpc(int npcId) {
		return instance.getNpc(npcId);
	}

	protected void sendMsg(int msg, int Obj, boolean isShout, int color) {
		sendMsg(msg, Obj, isShout, color, 0);
	}

	protected void sendMsg(int msg, int Obj, boolean isShout, int color, int time) {
		NpcShoutsService.getInstance().sendMsg(instance, msg, Obj, isShout, color, time);
	}

	protected void sendMsg(int msg) {
		sendMsg(msg, 0, false, 25);
	}
	
	@Override
	public void onExitInstance(Player player) {
	}

	@Override
	public void doReward(Player player) {
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		return false;
	}

	@Override
	public void onStopTraining(Player player) {
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
	}
	
	@Override
	public void onAggro(Npc npc) {
	}

	@Override
	public void onChangeStage(StageType type) {
	}
	
	@Override
	public void onChangeStageList(StageList list)
	{
	}

	@Override
	public StageType getStage() {
		return StageType.DEFAULT;
	}

	@Override
	public void onDropRegistered(Npc npc) {
	}

	@Override
	public void onGather(Player player, Gatherable gatherable) {
	}

	@Override
	public InstanceReward<?> getInstanceReward() {
		return null;
	}

	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		return false;
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
	}

	@Override
	public void onLeaveTeam(Player player) {
		
	}
	
	@Override
	public void onStartInstanceDestroy() {
		
	}

	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		return true;
	}
	
	@Override
	public void onAttack(Creature attacked, Creature attacker, int damage) {
		
	}
	
	@Override
	public void onApplyEffect(Creature effector, Creature effected, int skillId) {
		
	}
	
	@Override
	public void onEndEffect(Creature effector, Creature effected, int skillId) {
		
	}

	@Override
	public boolean canStartUseItem(Player player, Npc npc) {
		return true;
	}

	@Override
	public boolean canUseItem(Player player, Item item) {
		return true;
	}

	@Override
	public boolean isMorphOverride(Player player) {
		return false;
	}

	@Override
	public int getTitleId(Player player) {
		return player.getCommonData().getTitleId();
	}

	@Override
	public int getMorphId(Player player) {
		return 0;
	}

	@Override
	public void onSeeVisibleObject(Player player, VisibleObject object) {		
	}

	@Override
	public float getItemUseCooldownRate(ItemTemplate template) {
		return 1f;
	}

	@Override
	public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
		return 1f;
	}

	@Override
	public int getEffectDuration(Player player, Effect effect) {
		return effect.getDuration();
	}

	@Override
	public boolean canUseWindstream(Player player) {
		return true;
	}

	@Override
	public boolean handleChatMessage(Player player, String message) {
		return false;
	}

	@Override
	public boolean canSummonAttack(Player owner, Summon summon) {
		return true;
	}

	@Override
	public boolean canSummonCastspell(Player owner, Summon summon) {
		return true;
	}

	@Override
	public boolean canSummonCommand(Player owner, Summon summon) {
		return true;
	}

	@Override
	public boolean canShowBrand(Player player) {
		return true;
	}

	@Override
	public void onBeforeEnterInstance(Player player) {
		
	}
	
	@Override
	public void onRegisterOnEvent(Player player) {
		
	}
	
	@Override
	public TribeClass getTribe(Player player) {
		return null;
		
	}
	
	@Override
	public byte getNpcLevel(Npc npc) {
		return 0;
	}
	
	public boolean checkHWID(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getHddSerial() == null || b.getClientConnection().getHddSerial() == null)
			return true;
		if(a.getClientConnection().getHddSerial().equals(b.getClientConnection().getHddSerial()))
			return false;
		else
			return true;
	}
	
	public boolean checkMAC(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getMacAddress() == null || b.getClientConnection().getMacAddress() == null)
			return true;
		if(a.getClientConnection().getMacAddress().equals(b.getClientConnection().getMacAddress()))
			return false;
		else
			return true;
	}
	
	public boolean checkIP(Player a, Player b) {
		if(a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if(a.getClientConnection().getIP() == null || b.getClientConnection().getIP() == null)
			return true;
		if(a.getClientConnection().getIP().equals(b.getClientConnection().getIP()))
			return false;
		else
			return true;
	}

	@Override
	public void onPortalDialog() {
		// TODO Auto-generated method stub
		
	}
	
	public void openDoor(int doorId) {
		StaticDoor door = doors.get(doorId);
		if (door != null)
			door.setOpen(true);
	}
	
	public void sendMsg(String str) {
		instance.doOnAllPlayers((Player) -> {
			PacketSendUtility.sendMessage(Player, str);
		});
	}

	public void sendPacket(AionServerPacket packet) {
		instance.doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, packet);
		});
	}
	
	public void debug(Object msg) {
		System.out.println(msg);
	}

	@Override
	public boolean canFly() {
		return false;
	}

	@Override
	public boolean onRevive(Player player) {
		return false;
	}

	@Override
	public boolean onReviveItem(Player player) {
		return false;
	}

	@Override
	public boolean onReviveRebirth(Player player) {
		return false;
	}

	@Override
	public boolean onReviveSkills(Player player) {
		return false;
	}

	@Override
	public boolean onReviveDistanceSkills(Player player, Creature healer) {
		return false;
	}

	@Override
	public boolean canOpenDoor(StaticDoor door) {
		return false;
	}
	
	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time) {
		sp(npcId, x, y, z, h, 0, time);
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int staticId, final int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				spawn(npcId, x, y, z, h, staticId);
			}
		}, time);
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time, final String walkerId) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				Npc npc = (Npc)spawn(npcId, x, y, z, h);
				npc.getSpawn().setWalkerId(walkerId);
				WalkManager.startWalking((NpcAI2) npc.getAi2());
			}
		}, time);
	}

	protected void sendMsgByRace(final int msg, final Race race, int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			instance.doOnAllPlayers((Player) -> {
				if (Player.getRace().equals(race) || race.equals(Race.PC_ALL)) {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(msg));
				}
			});
		}, time);
	}

	@Override
	public void onLeaveZone(Npc npc, ZoneInstance zone) {
	}

	@Override
	public boolean isTitleOverride(Player player) {
		return false;
	}
}