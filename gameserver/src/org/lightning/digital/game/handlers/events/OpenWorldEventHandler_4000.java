/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.events;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.KillerSerisService;
import org.lightning.digital.game.engines.events.services.NpcPeriodicSpawnService;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.ResPlayerPositionService;
import org.lightning.digital.game.engines.events.services.TeamKillerSerisService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.geometry.Point3D;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_USE_OBJECT;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.ForItSelfModeService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;
import org.lightning.digital.game.world.models.InstanceType;

import com.aionemu.commons.services.CronService;
import com.aionemu.commons.utils.Rnd;

/**
 * @author Interlude
 */
@EventID(4000)
public class OpenWorldEventHandler_4000 extends GeneralEventHandler {
	protected int INVUL_SKILL_ID = 19145;
	protected int INVUL_SKILL_DURATION = 5000;
	private List<Object> tasks = new ArrayList<Object>();
	private List<Object> cronTasks = new ArrayList<Object>();
	protected static List<Point3D> hermitPos = new ArrayList<Point3D>();
	private List<Player> playersOnRegistration = new ArrayList<Player>();
	private Future<?> ratingInfoTask = null;
	protected NpcPeriodicSpawnService randomNpc;
	protected NpcPeriodicSpawnService randomNpc1;
	protected NpcPeriodicSpawnService randomNpc2;
	protected NpcPeriodicSpawnService randomNpc3;
	protected NpcPeriodicSpawnService randomNpc4;
	protected NpcPeriodicSpawnService randomNpc5;
	protected NpcPeriodicSpawnService randomNpc6;
	protected CustomEventInfoService eventInfoService;
	protected ResPlayerPositionService resPositionService;
	protected PeriodicRewardEndEventService rewardEndEventService;
	protected Future<?> bossTask;
	protected Future<?> bossTask2;
	protected Future<?> bossTask3;
	protected Future<?> bossTask4;
	private KillerSerisService killerSeries;
	private TeamKillerSerisService teamKillersSeries;
	private int deadNpcs = 0;

	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
		super.openAllDoors();
		initRandomSpawns();
		spawnShugoChest();
		spawnShugoChest2();
		spawnShugoChest3();
		spawnShugoChest4();
		initPositionsSpawns();
		startSpawnRandomNpcs();
		super.setRatingPoints(new PlayerEventRatingService(RatingType.ABYSS, EventRatingType.PLAYER, instance));
		this.eventInfoService = new CustomEventInfoService(instance, this.eventTemplate);
		if (this.resPositionService != null) {
			this.resPositionService.onDestroy();
		}

		this.resPositionService = new ResPlayerPositionService(instance, this.eventTemplate);
		this.rewardEndEventService = new PeriodicRewardEndEventService(instance, this.eventTemplate, this, "OW", 5);
		this.killerSeries = new KillerSerisService(instance);
		this.teamKillersSeries = new TeamKillerSerisService(instance);
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendTranslationMessage(player, 100049);
			}
			super.spawnEventObject(255512, 652.70514f, 1788.2394f, 256.19818f, (byte) 105, 0, 0); //север
			super.spawnEventObject(255513, 1709.3947f, 2622.1711f, 349.26068f, (byte) 88, 0, 0); //восток
			super.spawnEventObject(255514, 2653.8298f, 1435.9938f, 225.8754f, (byte) 2, 0, 0); //юг
			super.spawnEventObject(255515, 1624.3375f, 262.30438f, 346.68878f, (byte) 2, 0, 0); //запад
		}, 5 * 60 * 1000);
	}
	
	protected void spawnShugoChest() {
		switch(Rnd.get(1, 36)) {
		case 1:
			ShugoChestSpawnService(229713, 228.9608f, 1757.1163f, 233.94476f, (byte) 38, 30 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService(229713, 219.62137f, 1746.2024f, 233.62663f, (byte) 119, 30 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService(229713, 250.34142f, 1730.5975f, 230.593f, (byte) 19, 30 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService(229713, 293.26886f, 1727.2955f, 223.74292f, (byte) 113, 30 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService(229713, 301.65802f, 1715.3292f, 220.1456f, (byte) 109, 30 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService(229713, 360.25696f, 1738.6562f, 226.89105f, (byte) 8, 30 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService(229713, 374.0727f, 1760.5774f, 227.25f, (byte) 67, 30 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService(229713, 411.53867f, 1749.8379f, 222.10677f, (byte) 73, 30 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService(229713, 435.16425f, 1725.4242f, 222.32277f, (byte) 42, 30 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService(229713, 454.7961f, 1742.8591f, 222.54582f, (byte) 111, 30 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService(229713, 499.09268f, 1806.5969f, 232.76158f, (byte) 22, 30 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService(229713, 536.52277f, 1770.2628f, 237.7991f, (byte) 106, 30 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService(229713, 658.6207f, 1735.7694f, 264.31763f, (byte) 82, 30 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService(229713, 657.0879f, 1716.8427f, 267.125f, (byte) 106, 30 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService(229713, 673.9611f, 1702.7944f, 267.37256f, (byte) 116, 30 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService(229713, 728.733f, 1657.3291f, 271.17935f, (byte) 94, 30 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService(229713, 706.49774f, 1629.5846f, 265.1561f, (byte) 84, 30 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService(229713, 746.4688f, 1535.2795f, 275.268f, (byte) 70, 30 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService(229713, 785.5156f, 1545.9369f, 279.43945f, (byte) 68, 30 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService(229713, 859.3154f, 1580.7924f, 287.9572f, (byte) 18, 30 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService(229713, 402.4899f, 1636.3813f, 225.5374f, (byte) 85, 30 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService(229713, 371.5741f, 1677.454f, 223.68651f, (byte) 44, 30 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService(229713, 330.97308f, 1689.1017f, 223.66974f, (byte) 55, 30 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService(229713, 506.10144f, 1682.2163f, 237.71579f, (byte) 47, 30 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService(229713, 544.283f, 1606.875f, 247.98988f, (byte) 39, 30 * 60 * 1000);
			break;
		case 26:
			ShugoChestSpawnService(229713, 556.89746f, 1623.4836f, 246.48718f, (byte) 56, 30 * 60 * 1000);
			break;
		case 27:
			ShugoChestSpawnService(229713, 581.33124f, 1639.9469f, 249.78809f, (byte) 74, 30 * 60 * 1000);
			break;
		case 28:
			ShugoChestSpawnService(229713, 658.6529f, 1624.4583f, 259.52432f, (byte) 82, 30 * 60 * 1000);
			break;
		case 29:
			ShugoChestSpawnService(229713, 867.46674f, 1735.2704f, 304.4818f, (byte) 60, 30 * 60 * 1000);
			break;
		case 30:
			ShugoChestSpawnService(229713, 870.4652f, 1740.815f, 304.7096f, (byte) 27, 30 * 60 * 1000);
			break;
		case 31:
			ShugoChestSpawnService(229713, 872.23444f, 1748.0996f, 304.89468f, (byte) 65, 30 * 60 * 1000);
			break;
		case 32:
			ShugoChestSpawnService(229713, 816.3211f, 1744.3055f, 299.00098f, (byte) 116, 30 * 60 * 1000);
			break;
		case 33:
			ShugoChestSpawnService(229713, 762.7369f, 1852.4137f, 300.0488f, (byte) 90, 30 * 60 * 1000);
			break;
		case 34:
			ShugoChestSpawnService(229713, 728.04846f, 1873.6222f, 301.15036f, (byte) 1, 30 * 60 * 1000);
			break;
		case 35:
			ShugoChestSpawnService(229713, 959.7918f, 1845.4224f, 320.42117f, (byte) 66, 30 * 60 * 1000);
			break;
		case 36:
			ShugoChestSpawnService(229713, 831.21124f, 1860.1826f, 310.21213f, (byte) 114, 30 * 60 * 1000);
			break;

		}
	}

	protected void spawnShugoChest2() {
		switch(Rnd.get(1, 28)) {
		case 1:
			ShugoChestSpawnService2(229714, 1723.819f, 2372.499f, 368.28143f, (byte) 24, 35 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService2(229714, 1713.5181f, 2361.6812f, 370.68073f, (byte) 115, 35 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService2(229714, 1744.693f, 2314.7798f, 372.40796f, (byte) 19, 35 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService2(229714, 1767.8821f, 2292.049f, 373.12195f, (byte) 44, 35 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService2(229714, 1730.3171f, 2265.1692f, 371.9815f, (byte) 6, 35 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService2(229714, 1726.1737f, 2244.6724f, 370.52032f, (byte) 111, 35 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService2(229714, 1714.5974f, 2247.402f, 372.97562f, (byte) 62, 35 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService2(229714, 1707.2854f, 2261.8867f, 374.70724f, (byte) 63, 35 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService2(229714, 1612.8276f, 2233.1736f, 389.84482f, (byte) 51, 35 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService2(229714, 1574.7473f, 2248.9985f, 391.5626f, (byte) 51, 35 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService2(229714, 1516.0446f, 2269.0186f, 391.92566f, (byte) 29, 35 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService2(229714, 1480.8307f, 2311.9846f, 392.1971f, (byte) 49, 35 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService2(229714, 1464.3452f, 2327.3435f, 394.01733f, (byte) 46, 35 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService2(229714, 1459.9303f, 2396.54f, 400.79007f, (byte) 80, 35 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService2(229714, 1401.1348f, 2495.9019f, 380.25f, (byte) 81, 35 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService2(229714, 1477.4855f, 2490.7778f, 391.00842f, (byte) 59, 35 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService2(229714, 1361.6469f, 2592.0728f, 400.03116f, (byte) 0, 35 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService2(229714, 1360.2954f, 2647.9807f, 407.0969f, (byte) 4, 35 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService2(229714, 1444.986f, 2755.7742f, 398.08633f, (byte) 109, 35 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService2(229714, 1402.3085f, 2851.6577f, 384.18372f, (byte) 95, 35 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService2(229714, 1485.766f, 2849.5562f, 390.5116f, (byte) 53, 35 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService2(229714, 1532.943f, 2924.304f, 386.12433f, (byte) 94, 35 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService2(229714, 1595.6157f, 2920.462f, 377.92303f, (byte) 11, 35 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService2(229714, 1612.2057f, 2921.6404f, 375.8493f, (byte) 113, 35 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService2(229714, 1686.484f, 2876.552f, 365.78024f, (byte) 30, 35 * 60 * 1000);
			break;
		case 26:
			ShugoChestSpawnService2(229714, 1665.3507f, 2756.1174f, 367.6656f, (byte) 119, 35 * 60 * 1000);
			break;
		case 27:
			ShugoChestSpawnService2(229714, 1751.6025f, 2656.0806f, 355.99026f, (byte) 57, 35 * 60 * 1000);
			break;
		case 28:
			ShugoChestSpawnService2(229714, 1717.2065f, 2543.176f, 349.8034f, (byte) 45, 35 * 60 * 1000);
			break;
		}
	}

	protected void spawnShugoChest3() {
		switch(Rnd.get(1, 18)) {
		case 1:
			ShugoChestSpawnService3(229715, 2574.7039f, 1389.8541f, 242.34656f, (byte) 50, 40 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService3(229715, 2480.2979f, 1301.0085f, 229.53192f, (byte) 5, 40 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService3(229715, 2422.681f, 1329.848f, 226.48367f, (byte) 119, 40 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService3(229715, 2364.816f, 1261.7891f, 239.76157f, (byte) 27, 40 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService3(229715, 2243.802f, 1290.8597f, 235.21288f, (byte) 38, 40 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService3(229715, 2201.9282f, 1416.8115f, 233.125f, (byte) 43, 40 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService3(229715, 2336.082f, 1446.9604f, 226.85999f, (byte) 93, 40 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService3(229715, 2536.9944f, 1489.371f, 237.31851f, (byte) 89, 40 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService3(229715, 2421.5833f, 1457.725f, 232.9224f, (byte) 118, 40 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService3(229715, 2265.3816f, 1366.5161f, 237.48721f, (byte) 78, 40 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService3(229715, 2289.182f, 1281.1365f, 244.56032f, (byte) 35, 40 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService3(229715, 2344.2063f, 1259.2467f, 245.82678f, (byte) 25, 40 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService3(229715, 2415.8127f, 1214.7499f, 246.53528f, (byte) 53, 40 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService3(229715, 2337.584f, 1194.1741f, 256.6619f, (byte) 106, 40 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService3(229715, 2267.438f, 1138.4103f, 272.83337f, (byte) 70, 40 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService3(229715, 2250.1875f, 1129.7853f, 274.9497f, (byte) 89, 40 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService3(229715, 2498.26f, 1395.2058f, 248.76697f, (byte) 79, 40 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService3(229715, 2503.6025f, 1564.8253f, 227.81317f, (byte) 65, 40 * 60 * 1000);
			break;
		}
	}

	protected void spawnShugoChest4() {
		switch(Rnd.get(1, 25)) {
		case 1:
			ShugoChestSpawnService4(229716, 431.7869f, 141.42697f, 341.2592f, (byte) 59, 45 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService4(229716, 440.1271f, 152.94612f, 340.97534f, (byte) 19, 45 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService4(229716, 450.7263f, 251.72311f, 344.7327f, (byte) 39, 45 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService4(229716, 451.0913f, 277.85223f, 346.16986f, (byte) 35, 45 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService4(229716, 389.5579f, 261.5005f, 347.93027f, (byte) 22, 45 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService4(229716, 313.1836f, 268.4531f, 354.27808f, (byte) 63, 45 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService4(229716, 351.109f, 332.87994f, 348.75f, (byte) 31, 45 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService4(229716, 370.4176f, 376.60605f, 348.8813f, (byte) 18, 45 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService4(229716, 443.6998f, 379.07373f, 350.23123f, (byte) 1, 45 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService4(229716, 462.038f, 386.41736f, 350.4502f, (byte) 6, 45 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService4(229716, 497.5543f, 365.75064f, 349.96823f, (byte) 103, 45 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService4(229716, 492.7661f, 357.02258f, 349.96823f, (byte) 97, 45 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService4(229716, 502.3195f, 271.0379f, 347.37476f, (byte) 89, 45 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService4(229716, 767.0891f, 193.55173f, 357.6277f, (byte) 114, 45 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService4(229716, 736.848f, 358.56885f, 358.79544f, (byte) 91, 45 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService4(229716, 719.6108f, 304.6321f, 358.634f, (byte) 80, 45 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService4(229716, 780.088f, 334.34473f, 362.0683f, (byte) 46, 45 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService4(229716, 783.8511f, 150.90591f, 350.09985f, (byte) 4, 45 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService4(229716, 840.9697f, 158.1359f, 350.19525f, (byte) 54, 45 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService4(229716, 858.7765f, 176.30936f, 350.24014f, (byte) 97, 45 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService4(229716, 588.0161f, 247.58356f, 349.02502f, (byte) 33, 45 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService4(229716, 562.2058f, 442.63513f, 351.4496f, (byte) 29, 45 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService4(229716, 567.8193f, 474.9153f, 359.2055f, (byte) 0, 45 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService4(229716, 678.4823f, 514.2063f, 356.68915f, (byte) 94, 45 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService4(229716, 617.4226f, 479.6276f, 358.66946f, (byte) 63, 45 * 60 * 1000);
			break;
		}
	}

	public void ShugoChestSpawnService(final int npcId, float x, float y, float z, byte h, long time) {
		bossTask = ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				Iterator<Player> iter = World.getInstance().getPlayersIterator();
				while (iter.hasNext()) {
					Player p = iter.next();	
					TranslationService.getInstance().sendTranslationMessage(p, 100058);
				}
				spawnEventObject(npcId, x, y, z, (byte) h, 10000, 0);
			}
		}, time);
	}

	public void ShugoChestSpawnService2(final int npcId, float x, float y, float z, byte h, long time) {
		bossTask2 = ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				Iterator<Player> iter = World.getInstance().getPlayersIterator();
				while (iter.hasNext()) {
					Player p = iter.next();	
					TranslationService.getInstance().sendTranslationMessage(p, 100059);
				}
				spawnEventObject(npcId, x, y, z, (byte) h, 10000, 0);
			}
		}, time);
	}

	public void ShugoChestSpawnService3(final int npcId, float x, float y, float z, byte h, long time) {
		bossTask3 = ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				Iterator<Player> iter = World.getInstance().getPlayersIterator();
				while (iter.hasNext()) {
					Player p = iter.next();	
					TranslationService.getInstance().sendTranslationMessage(p, 100060);
				}
				spawnEventObject(npcId, x, y, z, (byte) h, 10000, 0);
			}
		}, time);
	}

	public void ShugoChestSpawnService4(final int npcId, float x, float y, float z, byte h, long time) {
		bossTask4 = ThreadPoolManager.getInstance().schedule(new Runnable() {
			@Override
			public void run() {
				Iterator<Player> iter = World.getInstance().getPlayersIterator();
				while (iter.hasNext()) {
					Player p = iter.next();	
					TranslationService.getInstance().sendTranslationMessage(p, 100061);
				}
				spawnEventObject(npcId, x, y, z, (byte) h, 10000, 0);
			}
		}, time);
	}

	public void onShugoChestSpawnService() {
		if(this.bossTask != null) {
			this.bossTask.cancel(true);
			this.bossTask = null;
		}
	}

	public void onShugoChestSpawnService2() {
		if(this.bossTask2 != null) {
			this.bossTask2.cancel(true);
			this.bossTask2 = null;
		}
	}
	
	public void onShugoChestSpawnService3() {
		if(this.bossTask3 != null) {
			this.bossTask3.cancel(true);
			this.bossTask3 = null;
		}
	}
	
	public void onShugoChestSpawnService4() {
		if(this.bossTask4 != null) {
			this.bossTask4.cancel(true);
			this.bossTask4 = null;
		}
	}

	private void initRandomSpawns() {
		this.randomNpc = new NpcPeriodicSpawnService(284856, 1, 900000, instance);
		this.randomNpc1 = new NpcPeriodicSpawnService(284855, 2, 720000, instance);
		this.randomNpc2 = new NpcPeriodicSpawnService(284857, 3, 600000, instance);
		this.randomNpc3 = new NpcPeriodicSpawnService(283817, 5, 300000, instance);
		this.randomNpc4 = new NpcPeriodicSpawnService(832931, 4, 900000, instance);
		this.randomNpc5 = new NpcPeriodicSpawnService(832930, 6, 600000, instance);
		this.randomNpc6 = new NpcPeriodicSpawnService(832929, 10, 300000, instance);
	}
	
	private void startSpawnRandomNpcs() {
		this.randomNpc.startSpawn();
		this.randomNpc1.startSpawn();
		this.randomNpc2.startSpawn();
		this.randomNpc3.startSpawn();
		this.randomNpc4.startSpawn();
		this.randomNpc5.startSpawn();
		this.randomNpc6.startSpawn();
	}

	private void initPositionsSpawns() {
        hermitPos.add(new Point3D(379.70648f, 1587.8417f, 302.69403f));
        hermitPos.add(new Point3D(658.92065f, 1609.5248f, 333.58224f));
        hermitPos.add(new Point3D(1653.8967f, 2742.5562f, 411.694f));
        hermitPos.add(new Point3D(1393.6012f, 2423.579f, 409.22324f));
        hermitPos.add(new Point3D(2656.574f, 1374.2693f, 261.01834f));
        hermitPos.add(new Point3D(2439.2842f, 1250.5232f, 265.13327f));
        hermitPos.add(new Point3D(1642.5884f, 84.82044f, 369.73514f));
        hermitPos.add(new Point3D(1680.5975f, 145.24582f, 392.50797f));
        hermitPos.add(new Point3D(1722.4551f, 1118.4366f, 341.22562f));
        hermitPos.add(new Point3D(1648.33f, 1463.9946f, 332.51187f));
        hermitPos.add(new Point3D(1439.59f, 1452.967f, 351.74683f));
        hermitPos.add(new Point3D(1552.9194f, 1202.3765f, 350.7151f));
        hermitPos.add(new Point3D(1776.0298f, 1396.2946f, 335.5983f));
        hermitPos.add(new Point3D(1727.2125f, 1563.0913f, 339.8185f));
        hermitPos.add(new Point3D(1677.6084f, 1518.645f, 332.9145f));
        hermitPos.add(new Point3D(1709.9568f, 1430.2155f, 324.8778f));
        hermitPos.add(new Point3D(1759.4777f, 1161.4752f, 353.0487f));
        
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 801.5271f, 1652.6606f, 282.20374f, (byte) 53));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 629.9277f, 1755.2454f, 259.58078f, (byte) 6));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 259.97037f, 1583.3043f, 217.33511f, (byte) 33));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1586.9824f, 2943.0032f, 378.9386f, (byte) 72));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1431.2958f, 2336.1216f, 400.30106f, (byte) 118));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1757.7279f, 2467.0977f, 363.2846f, (byte) 74));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 2751.75f, 1381.6232f, 230.53148f, (byte) 28));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 2512.0488f, 1416.8237f, 237.83136f, (byte) 59));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 2215.5762f, 1427.5463f, 233.24626f, (byte) 112));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1861.5734f, 232.4948f, 357.75f, (byte) 35));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1453.5043f, 262.92212f, 345.40164f, (byte) 78));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1190.3928f, 261.04456f, 372.79578f, (byte) 27));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1373.6174f, 1344.0487f, 338.18414f, (byte) 107));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1357.1171f, 1286.9061f, 339.82892f, (byte) 92));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1380.8926f, 1233.4015f, 339.8475f, (byte) 35));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1312.8761f, 1236.287f, 344.39258f, (byte) 5));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1361.1604f, 1397.0624f, 335.21603f, (byte) 12));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1836.2332f, 1309.2705f, 322.72086f, (byte) 14));
        
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 522.75385f, 1756.4592f, 236.75f, (byte) 103));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 246.5065f, 1652.3694f, 214.375f, (byte) 4));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 658.0259f, 1595.1635f, 259.95096f, (byte) 5));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 933.563f, 1530.2421f, 289.5f, (byte) 29));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 807.6247f, 1516.8485f, 287.39392f, (byte) 51));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1728.8557f, 2254.1619f, 370.77814f, (byte) 75));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1454.5382f, 2690.2683f, 404.0263f, (byte) 75));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1426.4779f, 2559.8425f, 388.62534f, (byte) 108));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1579.8683f, 2341.9473f, 391.5f, (byte) 112));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1762.2722f, 2503.635f, 361.13623f, (byte) 64));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1668.474f, 2747.661f, 367.19073f, (byte) 19));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2439.257f, 1271.6321f, 227.75f, (byte) 28));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2580.4822f, 1444.8712f, 237.30685f, (byte) 106));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2708.9727f, 1576.868f, 224.06703f, (byte) 80));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2701.7954f, 1283.797f, 245.625f, (byte) 45));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2794.2593f, 1186.8175f, 245.97171f, (byte) 56));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1673.501f, 500.38754f, 353.39923f, (byte) 77));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1561.1869f, 305.8382f, 347.26422f, (byte) 89));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1455.566f, 144.07521f, 341.125f, (byte) 35));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1222.1597f, 344.92822f, 366.432f, (byte) 100));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1523.5612f, 266.95355f, 349.8096f, (byte) 102));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1760.199f, 1070.0967f, 311.8622f, (byte) 66));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1635.1953f, 1138.1792f, 328.47455f, (byte) 48));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1572.9644f, 1538.6108f, 303.69244f, (byte) 71));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1511.4105f, 1411.5763f, 300.375f, (byte) 117));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1551.9176f, 1273.546f, 300.49484f, (byte) 117));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1775.2747f, 985.1056f, 310.54535f, (byte) 83));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1803.6638f, 1182.1473f, 309.0302f, (byte) 44));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1715.6533f, 1220.6656f, 308.27167f, (byte) 58));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1638.0856f, 1271.786f, 300.49466f, (byte) 42));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1521.2938f, 1543.6714f, 302.91922f, (byte) 72));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1367.0662f, 1336.2137f, 338.18414f, (byte) 14));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1365.0039f, 1283.1565f, 339.82892f, (byte) 68));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1326.126f, 1234.6893f, 342.93875f, (byte) 5));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1321.9738f, 1246.803f, 342.93997f, (byte) 4));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1344.2041f, 1243.4841f, 342.94427f, (byte) 63));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1339.3884f, 1255.8683f, 342.9442f, (byte) 81));
        
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 709.2616f, 1590.4006f, 268.4404f, (byte) 32));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 758.30743f, 1761.6915f, 267.47107f, (byte) 54));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 340.64362f, 1688.0323f, 223.42387f, (byte) 36));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 430.5256f, 1795.6495f, 217.57211f, (byte) 95));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 601.8237f, 1887.7266f, 247.94153f, (byte) 92));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 520.2892f, 1848.4126f, 236.8754f, (byte) 85));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 542.6404f, 1960.1519f, 252.6882f, (byte) 80));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1399.4739f, 2452.922f, 387.71838f, (byte) 116));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1548.8594f, 2224.4265f, 394.97333f, (byte) 10));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1734.6224f, 2685.4275f, 359.0239f, (byte) 45));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1650.6128f, 2936.0166f, 373.54944f, (byte) 70));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1563.8484f, 2930.8289f, 381.63202f, (byte) 72));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1394.0276f, 2783.0344f, 390.9862f, (byte) 12));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2647.5706f, 1565.9404f, 222.22316f, (byte) 61));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2448.2834f, 1570.168f, 227.21785f, (byte) 105));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2732.8423f, 1459.0114f, 223.70508f, (byte) 39));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2538.0447f, 1440.1783f, 232.9252f, (byte) 64));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2434.3337f, 1475.8461f, 234.45029f, (byte) 88));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2344.1409f, 1403.5574f, 236.43622f, (byte) 27));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2289.2437f, 1316.7319f, 238.4679f, (byte) 84));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1392.9906f, 255.84875f, 347.25116f, (byte) 92));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1529.2758f, 208.64458f, 342.0598f, (byte) 39));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1352.6743f, 396.94223f, 349.6839f, (byte) 94));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1418.491f, 432.71414f, 344.5f, (byte) 69));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1455.9528f, 351.75586f, 349.96823f, (byte) 92));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1724.4491f, 175.94464f, 347.21848f, (byte) 85));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1586.9591f, 492.63394f, 359.6443f, (byte) 90));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1555.8973f, 1678.0168f, 316.13678f, (byte) 3));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1679.394f, 1464.9808f, 305.79926f, (byte) 78));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1681.1998f, 1329.9026f, 303.2872f, (byte) 94));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1578.5243f, 1213.6036f, 335.9733f, (byte) 34));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1524.5753f, 1282.2452f, 337.40906f, (byte) 84));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1480.9937f, 1349.8801f, 336.60178f, (byte) 85));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1474.5599f, 1232.7501f, 338.18585f, (byte) 92));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1419.215f, 1366.9534f, 338.2098f, (byte) 75));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1378.9393f, 1312.6183f, 336.6454f, (byte) 113));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1398.4403f, 1301.2114f, 336.79462f, (byte) 4));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1867.2869f, 1296.9438f, 312.125f, (byte) 30));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1788.8335f, 1420.4348f, 294.46872f, (byte) 36));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1685.4111f, 1503.0507f, 306.64722f, (byte) 99));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1656.3525f, 1652.7264f, 301.7388f, (byte) 97));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1585.0626f, 1408.4888f, 302.5025f, (byte) 91));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1370.6466f, 1330.1311f, 338.18414f, (byte) 6));
        
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 660.96436f, 1728.9308f, 265.51074f, (byte) 63));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 617.28485f, 1911.9823f, 244.0803f, (byte) 81));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 527.55383f, 1606.0122f, 246.99847f, (byte) 56));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 314.55225f, 1612.8159f, 216.88806f, (byte) 21));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 429.63242f, 1860.2656f, 218.53958f, (byte) 17));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 436.80206f, 1635.4742f, 248.83943f, (byte) 67));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 310.99844f, 1774.712f, 227.589f, (byte) 28));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 554.318f, 1734.7434f, 234.64487f, (byte) 7));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 672.4245f, 1816.0101f, 256.85233f, (byte) 53));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 815.7901f, 1680.4745f, 283.4115f, (byte) 88));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1618.3998f, 2237.2864f, 389.38593f, (byte) 115));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1764.3401f, 2262.3806f, 374.81885f, (byte) 47));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1744.4438f, 2382.0017f, 367.22226f, (byte) 35));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1686.532f, 2527.5713f, 352.7371f, (byte) 29));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1725.2001f, 2607.6245f, 350.85614f, (byte) 44));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1708.6355f, 2840.6558f, 366.166f, (byte) 59));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1588.5079f, 2907.8552f, 379.23175f, (byte) 57));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1460.3577f, 2868.057f, 387.5f, (byte) 96));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1370.4204f, 2601.047f, 399.18408f, (byte) 110));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1467.9125f, 2314.796f, 394.34714f, (byte) 117));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2726.0352f, 1557.3881f, 226.96396f, (byte) 79));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2686.4312f, 1420.6976f, 229.7442f, (byte) 45));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2567.6926f, 1407.9609f, 237.5122f, (byte) 60));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2487.395f, 1477.3185f, 224.90604f, (byte) 84));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2496.0588f, 1345.8519f, 231.12677f, (byte) 90));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2380.5637f, 1358.5371f, 225.35907f, (byte) 97));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2244.159f, 1310.5043f, 235.85342f, (byte) 31));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2224.9297f, 1452.1115f, 231.39772f, (byte) 110));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2317.6938f, 1473.2227f, 228.18228f, (byte) 93));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2410.6584f, 1359.3224f, 227.58145f, (byte) 114));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1823.0498f, 217.71767f, 358.5112f, (byte) 62));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1678.8428f, 316.63934f, 345.71762f, (byte) 78));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1590.8551f, 200.45282f, 354.07858f, (byte) 51));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1654.7091f, 112.27796f, 349.14236f, (byte) 18));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1405.8303f, 186.31667f, 342.78958f, (byte) 45));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1528.4749f, 325.82523f, 352.07812f, (byte) 56));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1469.457f, 408.24606f, 349.625f, (byte) 78));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1257.6455f, 217.37424f, 348.89716f, (byte) 10));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1263.1333f, 493.47086f, 360.5211f, (byte) 95));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1224.6469f, 351.23517f, 365.85297f, (byte) 111));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1458.0591f, 1075.6892f, 333.35092f, (byte) 115));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1657.5559f, 1048.1482f, 316.59256f, (byte) 0));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1861.4259f, 909.15594f, 297.8755f, (byte) 2));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1822.5913f, 1207.3092f, 313.34595f, (byte) 27));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1592.5721f, 1486.8256f, 303.23227f, (byte) 46));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1439.0261f, 1512.0364f, 301.95377f, (byte) 75));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1664.3739f, 1195.3136f, 314.84396f, (byte) 88));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1839.8861f, 1043.4109f, 305.05136f, (byte) 1));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1542.2742f, 1114.155f, 324.41895f, (byte) 53));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1466.84f, 1313.6394f, 335.0f, (byte) 36));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1771.7736f, 1552.4507f, 313.1389f, (byte) 33));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1593.8323f, 1673.5498f, 312.03143f, (byte) 59));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1421.5565f, 1749.665f, 320.875f, (byte) 59));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1342.4275f, 1629.8539f, 332.29553f, (byte) 55));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1481.8127f, 1652.7626f, 312.83905f, (byte) 56));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1527.1697f, 1814.5387f, 313.5f, (byte) 81));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1371.191f, 1953.9607f, 325.93048f, (byte) 52));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1303.2075f, 1811.7754f, 332.5236f, (byte) 107));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1360.4506f, 1794.5508f, 326.2627f, (byte) 89));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1523.2217f, 1712.64f, 316.70312f, (byte) 92));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1408.8096f, 1364.9183f, 338.2098f, (byte) 112));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1361.4343f, 1253.152f, 339.94598f, (byte) 19));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1357.9995f, 1262.0934f, 339.94678f, (byte) 119));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1376.0898f, 1271.4319f, 339.9475f, (byte) 78));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1380.8989f, 1260.6818f, 339.9464f, (byte) 57));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1880.8784f, 977.5488f, 302.7356f, (byte) 66));
        
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 562.22955f, 1732.8594f, 235.26434f, (byte) 105));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 633.5131f, 1763.959f, 259.07184f, (byte) 12));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1681.0948f, 2562.5735f, 346.125f, (byte) 19));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 2645.1904f, 1477.9368f, 221.875f, (byte) 95));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1637.2013f, 289.14545f, 344.17493f, (byte) 85));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1397.2979f, 1242.3159f, 336.97812f, (byte) 12));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1371.4232f, 1294.1394f, 336.6797f, (byte) 33));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1517.0397f, 1402.642f, 337.69073f, (byte) 88));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1463.7975f, 1223.1068f, 338.1393f, (byte) 87));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1425.9126f, 1230.9464f, 338.80106f, (byte) 29));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1507.694f, 1350.2667f, 336.66013f, (byte) 66));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1632.647f, 1400.4017f, 304.39642f, (byte) 110));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1724.0939f, 1238.7002f, 307.91833f, (byte) 92));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1705.5797f, 1120.0968f, 315.47372f, (byte) 90));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1852.3115f, 1156.8816f, 308.10553f, (byte) 20));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1849.7938f, 1031.4304f, 302.41898f, (byte) 72));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1765.6857f, 824.4426f, 309.0f, (byte) 90));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1700.1443f, 1443.3102f, 307.20688f, (byte) 45));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1762.6752f, 1578.2125f, 316.28986f, (byte) 23));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1575.2053f, 1585.1707f, 303.97433f, (byte) 73));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1419.8839f, 1636.8318f, 330.02103f, (byte) 66));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1498.5692f, 1709.0221f, 315.0f, (byte) 41));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1486.8431f, 1820.9279f, 316.62128f, (byte) 39));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1487.7302f, 1774.7462f, 315.2202f, (byte) 77));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1807.3063f, 1427.8514f, 293.22214f, (byte) 16));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1921.0674f, 1406.7861f, 292.07513f, (byte) 111));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1828.9812f, 1654.8894f, 318.05453f, (byte) 64));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1804.8715f, 1582.2549f, 321.73395f, (byte) 75));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1659.7557f, 1588.0015f, 302.59473f, (byte) 67));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1970.7997f, 1577.2787f, 292.19022f, (byte) 64));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1867.6853f, 1283.0243f, 314.12195f, (byte) 80));
        
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 502.76282f, 1913.8046f, 237.66046f, (byte) 69));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 401.5379f, 1617.2853f, 225.78954f, (byte) 75));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1628.4635f, 2170.4043f, 395.71228f, (byte) 3));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1519.6748f, 2887.5198f, 385.92535f, (byte) 75));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1736.1704f, 2707.0723f, 362.98462f, (byte) 114));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2485.2317f, 1487.0209f, 225.80324f, (byte) 42));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2407.6343f, 1360.0515f, 227.11607f, (byte) 86));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2500.2646f, 1258.7993f, 227.70859f, (byte) 27));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1443.7592f, 297.66016f, 349.96823f, (byte) 73));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1287.1594f, 197.69742f, 348.875f, (byte) 64));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1700.8615f, 333.4628f, 349.03653f, (byte) 13));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1468.6992f, 1377.6716f, 336.64313f, (byte) 81));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1525.5254f, 1254.9935f, 336.9434f, (byte) 64));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1446.5555f, 1220.38f, 338.13934f, (byte) 113));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1413.1714f, 1233.4148f, 338.80106f, (byte) 25));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1501.5771f, 1358.1539f, 336.66013f, (byte) 65));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1808.289f, 822.81616f, 307.44266f, (byte) 68));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1742.8896f, 860.8379f, 306.73297f, (byte) 54));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1539.8646f, 1776.079f, 313.7331f, (byte) 101));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1518.3638f, 1806.5441f, 313.60214f, (byte) 40));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1526.9653f, 1817.682f, 313.61078f, (byte) 35));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1481.8735f, 1808.3042f, 315.875f, (byte) 115));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1476.2721f, 1798.3484f, 315.767f, (byte) 0));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1844.9235f, 1395.4512f, 293.88852f, (byte) 106));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1513.6111f, 1020.55865f, 330.12402f, (byte) 34));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1569.7017f, 1155.4382f, 337.05594f, (byte) 20));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1587.8822f, 1220.1793f, 338.7465f, (byte) 22));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1679.7792f, 1324.9343f, 303.5722f, (byte) 93));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1747.6171f, 1088.719f, 315.36087f, (byte) 114));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1903.7124f, 882.833f, 298.6752f, (byte) 79));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1802.1617f, 848.97833f, 307.17874f, (byte) 60));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1676.942f, 817.37006f, 307.552f, (byte) 65));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1448.8602f, 903.68616f, 335.9557f, (byte) 89));
        
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 600.58746f, 1570.6366f, 253.4515f, (byte) 7));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 836.09827f, 1680.5865f, 287.6407f, (byte) 5));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 918.741f, 1559.578f, 290.67133f, (byte) 103));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 726.43567f, 1584.6824f, 270.77722f, (byte) 53));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 721.64954f, 1779.4476f, 267.7281f, (byte) 32));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1367.7552f, 2600.4316f, 399.84985f, (byte) 81));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1440.1063f, 2337.8057f, 398.37936f, (byte) 100));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1768.9296f, 2265.2415f, 375.34897f, (byte) 20));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1751.5513f, 2506.814f, 359.8189f, (byte) 51));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1645.5939f, 2950.4045f, 374.47482f, (byte) 37));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2280.6804f, 1411.7229f, 225.14232f, (byte) 50));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2355.4814f, 1301.8335f, 232.3866f, (byte) 2));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2531.7764f, 1392.8036f, 239.18091f, (byte) 17));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2684.238f, 1458.8182f, 224.53894f, (byte) 11));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2628.9585f, 1612.5519f, 222.40224f, (byte) 52));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1433.9619f, 169.881f, 341.0f, (byte) 40));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1364.9331f, 389.4271f, 349.625f, (byte) 65));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1470.5364f, 379.89963f, 349.96823f, (byte) 118));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1596.0295f, 247.8055f, 348.7603f, (byte) 119));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1757.0099f, 275.18362f, 356.1492f, (byte) 0));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1456.2969f, 1060.3811f, 331.1859f, (byte) 5));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1589.866f, 1054.6313f, 330.65607f, (byte) 7));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1588.7673f, 1206.187f, 336.6004f, (byte) 47));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1630.2667f, 1362.7883f, 306.49927f, (byte) 59));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1578.7194f, 1345.928f, 315.54858f, (byte) 70));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1488.5413f, 1257.9819f, 336.70352f, (byte) 86));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1505.5182f, 1378.6783f, 341.56015f, (byte) 10));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1533.2501f, 1390.9052f, 341.44714f, (byte) 77));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1460.5356f, 1318.8627f, 335.0f, (byte) 70));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1449.7847f, 1314.8688f, 335.0f, (byte) 67));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1445.2367f, 1303.1898f, 335.0f, (byte) 82));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1448.9525f, 1291.366f, 335.0f, (byte) 99));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1458.0009f, 1284.3123f, 335.0f, (byte) 108));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1475.1792f, 1294.3956f, 335.0f, (byte) 66));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1469.8993f, 1309.3127f, 335.0f, (byte) 32));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1432.982f, 1351.8323f, 336.65924f, (byte) 57));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1444.2535f, 1357.6027f, 337.0309f, (byte) 31));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1498.2847f, 1364.9175f, 336.66013f, (byte) 70));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1572.0503f, 1508.4545f, 301.7102f, (byte) 34));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1462.357f, 1521.9644f, 303.47546f, (byte) 62));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1944.7195f, 950.3588f, 305.6602f, (byte) 18));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1544.003f, 903.6498f, 322.93338f, (byte) 59));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1403.8033f, 977.0694f, 336.27853f, (byte) 24));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1661.4376f, 961.15137f, 313.33984f, (byte) 100));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1864.0166f, 1432.1012f, 291.5f, (byte) 21));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1920.0394f, 1535.2805f, 304.48523f, (byte) 34));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1793.731f, 1255.6375f, 314.36987f, (byte) 69));
	}

	private void stopRatingTask() {
		if (this.ratingInfoTask != null) {
			this.ratingInfoTask.cancel(false);
			this.ratingInfoTask = null;
		}

	}

	public void onPlayerLogin(Player player) {
		super.onPlayerLogin(player);
		super.cancelPeriodicDamage(player);
		if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
			PlayerGroupService.removePlayer(player);
			this.onCancelBandit(player, true);
		} else if (player.getEventSettings().isBandit()) {
			this.onCancelBandit(player, false);
		}

	}

	public void onPlayerLogOut(Player player) {
		super.onPlayerLogOut(player);
		super.cancelPeriodicDamage(player);
		if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
			PlayerGroupService.removePlayer(player);
			this.onCancelBandit(player, true);
		} else if (player.getEventSettings().isBandit()) {
			this.onCancelBandit(player, false);
		}

	}

	public void onExitEvent(Player player) {
		super.onExitEvent(player);
		super.cancelPeriodicDamage(player);
		if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
			PlayerGroupService.removePlayer(player);
			this.onCancelBandit(player, true);
		} else if (player.getEventSettings().isBandit()) {
			this.onCancelBandit(player, false);
		}

	}

	public void onEventDestroy() {
		this.stopTasks();
		this.stopRatingTask();
		Iterator<?> var1 = this.instance.getPlayersInside().iterator();

		while (var1.hasNext()) {
			Player p = (Player) var1.next();
			TeleportService2.teleportFromEvent(p);
	         this.eventInfoService.sendTimer(p, true);
		}

		super.onEventDestroy();
		this.randomNpc.onInstanceDestroy();
		this.randomNpc1.onInstanceDestroy();
		this.randomNpc2.onInstanceDestroy();
		this.randomNpc3.onInstanceDestroy();
		this.randomNpc4.onInstanceDestroy();
		this.randomNpc5.onInstanceDestroy();
		this.randomNpc6.onInstanceDestroy();
		this.resPositionService.onDestroy();
	}

	private void stopTasks() {
		Iterator<?> var1;
		Future<?> task;
		for (var1 = this.tasks.iterator(); var1.hasNext(); task = null) {
			task = (Future<?>) var1.next();
			task.cancel(false);
		}

		var1 = this.cronTasks.iterator();

		while (var1.hasNext()) {
			Runnable r = (Runnable) var1.next();
			CronService.getInstance().cancel(r);
		}

	}

	public void onRegisterOnEvent(Player player) {
		this.playersOnRegistration.add(player);
	}

	public void onEnterEvent(Player player) {
	      this.eventInfoService.sendTimer(player, false);
		super.onEnterEvent(player);
		PlayerAllianceService.removePlayer(player);
	}

	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
	    this.eventInfoService.sendTimer(player, true);
		this.killerSeries.resetKills(player);
		ForItSelfModeService.removeHermit(player);
		this.resPositionService.removeResPos(player);
		PlayerGroupService.removePlayer(player);
		this.cancelPeriodicDamage(player);
		this.eventInfoService.sendTimer(player, true);
		this.onCancelBandit(player, true);
		this.teamKillersSeries.resetKills(player);
	}

	public void onLeaveTeam(Player player) {
		super.onLeaveTeam(player);
		if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
			PlayerGroupService.removePlayer(player);
			this.onCancelBandit(player, true);
		} else if (player.getEventSettings().isBandit()) {
			this.onCancelBandit(player, false);
		}

	}

	public boolean handleChatMessage(Player player, String message) {
		if (message.equalsIgnoreCase("..peace")) {
			if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
				if (player.getCurrentGroup().isLeader(player)) {
					Iterator<?> var3 = player.getCurrentGroup().getOnlineMembers().iterator();

					while (var3.hasNext()) {
						Player member = (Player) var3.next();
						if (member.getEventSettings().isOutcast()) {
							this.onCancelBandit(member, true);
						}
					}
				} else {
					TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
							new Object[] { "Для использования отмены изгоя, необходимо быть лидером группы." });
				}
			}

			if (!player.isInTeam() && player.getEventSettings().isBandit()) {
				this.onCancelBandit(player, false);
			}
		}

		return false;
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
			||	skill.getSkillTemplate().hasEscape()) {
			return false;
		}
		return true;
	}

	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {

		if(victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		Player killer = null;
		if (lastAttacker instanceof Player) {
			killer = (Player) lastAttacker;
			onPvpKill(victim, killer);
		}
		else if(lastAttacker.getMaster() instanceof Player) {
			killer = (Player) lastAttacker.getMaster();
			onPvpKill(victim, killer);
		}
		boolean showPacket = victim.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(victim, new SM_DIE(victim.canUseRebirthRevive(), victim.haveSelfRezItem(), 0, 8));
		}
		if (lastAttacker instanceof Player || lastAttacker.getMaster() instanceof Player) {
			this.killerSeries.killedSuperKiller(killer, victim);
			this.killerSeries.resetKills(victim);
			this.teamKillersSeries.killedSuperKiller(killer, victim);
			this.teamKillersSeries.resetKills(victim);
			super.getRatingPoints().increasePoints(killer, victim, true);
		}
		return true;
	}
	
	public void onDie(Npc npc, Creature lastAttacker) {
		switch(npc.getNpcId()) {
			case 255512:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100050);
				}
				spawnBossUpdate();
				break;
			case 255513:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100051);
				}
				spawnBossUpdate();
				break;
			case 255514:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100052);
				}
				spawnBossUpdate();
				break;
			case 255515:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100053);
				}
				spawnBossUpdate();
				break;
			case 229713:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100062);
				}
				break;
			case 229714:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100063);
				}
				break;
			case 229715:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100064);
				}
				break;
			case 229716:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100065);
				}
				break;

			case 255516:
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100054);
				}
				int eRace = npc.getAggroList().getDamageForRace(Race.ELYOS);
				int aRace = npc.getAggroList().getDamageForRace(Race.ASMODIANS);
				Race winnerRace = null;
				
				if (eRace > aRace) {
					winnerRace = Race.ELYOS;
				}
				else if (aRace > eRace) {
					winnerRace = Race.ASMODIANS;
				}
				
				if (winnerRace == null) {
					return;
				}
				for (Player player : winnerRace == Race.ELYOS ? instance.getElyPlayersInside() : instance.getAsmoPlayersInside()) {
					if (player.getRace() != winnerRace)
						continue;
					if (npc.getAggroList().getPlayerDamage(player) < 50000)
						continue;
//					if (points.getPlayerAp(player.getObjectId()) < 10000)
//						continue;
					if(MathUtil.getDistance(player, npc) > GroupConfig.GROUP_MAX_DISTANCE)
						continue;
					
					log.info(player.getName()+ " got reward for RvR RAID Boss");
						ItemService.addItem(player, 186000143, 300);
						ItemService.addItem(player, 186000325, 300);
						ItemService.addItem(player, 186000180, 150);
				}
				break;
		}
	}
	
	private void spawnBossUpdate() {
		this.deadNpcs++;
		if (this.deadNpcs == 4) {
			ThreadPoolManager.getInstance().schedule(() -> {
				for (Player player : instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100055);
				}
			}, 30 * 1000);
			ThreadPoolManager.getInstance().schedule(() -> {
				for (Player player : instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100056);
				}
				super.spawnEventObject(255516, 1467.0367f, 1303.3923f, 336.0623f, (byte) 8, 0, 0);
			}, 60 * 10000);
		}
	}

	private void onPvpKill(Player victim, Player killer) {
	  	if(killer.getObjectId() != victim.getObjectId()) {
	  		PvpService.getInstance().doReward(victim);
			this.killerSeries.increaseKills(killer);
			this.teamKillersSeries.increaseKills(killer);
		}
	}

	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		SkillEngine.getInstance().applyEffectDirectly(this.INVUL_SKILL_ID, player, player, this.INVUL_SKILL_DURATION);
		if (!player.getEventSettings().isBandit() && !player.getEventSettings().isOutcast()) {
			super.teleportToEventStart(player);
		} else {
			this.resPositionService.teleportToResPosition(player);
		}

		player.getKnownList().doUpdate();
		return true;
	}

	public boolean canActionItems(Player player, Item item, int eventId) {
		if (this.eventTemplate.getEventId() != eventId) {
			return false;
		} else {
			switch (item.getItemId()) {
			case 188090052:
				if (!player.getEventSettings().isBandit() && !player.getEventSettings().isOutcast()) {
					if (!player.isInTeam()) {
						return true;
					}

					TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
							new Object[] { "Необходимо быть вне группы, чтобы использовать метку бандита", " " });
					return false;
				}

				TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
						new Object[] { "Невозможно использовать в статусе Бандита/Изгоя..", " " });
				return false;
			case 188090053:
				if (!player.getEventSettings().isBandit() && !player.getEventSettings().isOutcast()) {
					if (player.isInTeam() && player.isInGroup2()) {
						if (player.getCurrentTeam().isLeader(player)) {
							return true;
						}

						TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
								new Object[] { "Необходимо быть лидером группы для использования метки изгоя.", " " });
						return false;
					}

					TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
							new Object[] { "Необходимо состоять в группе.", " " });
					return false;
				}

				TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
						new Object[] { "Невозможно использовать в статусе Бандита/Изгоя..", " " });
				return false;
			default:
				return false;
			}
		}
	}

	public void actionItems(Player player, Item item, int eventId) {
		if (this.eventTemplate.getEventId() == eventId) {
			if (player.getWorldId() == this.eventTemplate.getWorldId() || player.isInTeam()) {
				switch (item.getItemId()) {
				case 188090052:
					this.onUseBandit(player, false);
					player.getInventory().decreaseByItemId(188090052, 1L);
					break;
				case 188090053:
					this.onUseBandit(player, true);
					player.getInventory().decreaseByItemId(188090053, 1L);
				}

			}
		}
	}

	private void onCancelBandit(Player player, boolean group) {
		ForItSelfModeService.removeHermit(player);
		this.resPositionService.removeResPos(player);
		if (group) {
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
					new Object[] { "Режим Изгоя деактивирован.", " " });
			player.getEventSettings().setOutcast(false);
		} else {
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
					new Object[] { "Режим Бандит деактивирован.", " " });
			player.getEventSettings().setBandit(false);
		}

		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		super.teleportToEventStart(player);
		player.getKnownList().doUpdate();
	}

	private void onUseBandit(final Player player, boolean group) {
		ItemUseObserver observer = new ItemUseObserver() {
			public void abort() {
				player.getController().cancelTask(TaskId.ACTION_ITEM_NPC);
				PacketSendUtility.broadcastPacket(player,
						new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, player.getObjectId()), true);
				PacketSendUtility.sendPacket(player,
						new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 0, 2));
				player.getObserveController().removeObserver(this);
			}
		};
		player.getObserveController().addObserver(observer);
		PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 5000, 1));
		PacketSendUtility.broadcastPacket(player,
				new SM_EMOTION(player, EmotionType.START_QUESTLOOT, 0, player.getObjectId()), true);
		player.getController().addTask(TaskId.ACTION_ITEM_NPC, ThreadPoolManager.getInstance().schedule(() -> {
			PacketSendUtility.broadcastPacket(player,
					new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, player.getObjectId()), true);
			PacketSendUtility.sendPacket(player,
					new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 5000, 2));
			player.getObserveController().removeObserver(observer);
			if (group) {
				player.getCurrentGroup().setLookGroup(true);
				player.getCurrentGroup().setLookInviteGroup(true);
				Point3D point = (Point3D) hermitPos.get(Rnd.get(0, hermitPos.size() - 1));
				Iterator<?> var5 = player.getCurrentTeam().getOnlineMembers().iterator();

				while (var5.hasNext()) {
					Player member = (Player) var5.next();
					if (member.getWorldId() == this.eventTemplate.getWorldId()) {
						ForItSelfModeService.setHermit(member);
						TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
								new Object[] { "Режим Изгоев активирован.", " " });
						this.resPositionService.setNewResPos(member, point);
						member.setResPosX(member.getX());
						member.setResPosY(member.getY());
						member.setResPosZ(member.getZ());
						member.getEventSettings().setOutcast(true);
						member.getController().addTask(TaskId.EVENT_BANDIT,
								ThreadPoolManager.getInstance().schedule(() -> {
									if (InstanceType.isInPVP(member)) {
										this.onCancelBandit(member, true);
									}

								}, 600000L));
						PacketSendUtility.sendPacket(member, new SM_PLAYER_INFO(member, false));
						this.resPositionService.teleportToResPosition(member);
					}
				}
			} else {
				ForItSelfModeService.setHermit(player);
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
						new Object[] { "Режим 'Бандит активирован.", " " });
				this.resPositionService.setNewResPos(player, (Point3D) hermitPos.get(Rnd.get(0, hermitPos.size() - 1)));
				player.setResPosX(player.getX());
				player.setResPosY(player.getY());
				player.setResPosZ(player.getZ());
				player.getEventSettings().setBandit(true);
				player.getController().addTask(TaskId.EVENT_BANDIT, ThreadPoolManager.getInstance().schedule(() -> {
					if (InstanceType.isInPVP(player)) {
						this.onCancelBandit(player, false);
					}

				}, 600000L));
				PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
				this.resPositionService.teleportToResPosition(player);
			}

		}, 5000L));
	}

	public boolean isInSameTeamOverriden() {
		return true;
	}

	public boolean isInSameTeam(Player p1, Player p2) {
		return p1.getEventSettings().isOutcast() && p2.getEventSettings().isOutcast()
				&& p1.getCurrentGroup().getObjectId() == p2.getCurrentGroup().getObjectId();
	}

}