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
@EventID(4001)
public class OpenWorldEventHandler_4001 extends GeneralEventHandler {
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
			super.spawnEventObject(255512, 622.4535f, 1333.4951f, 287.25f, (byte) 113, 0, 0); //север
			super.spawnEventObject(255513, 1441.3875f, 2751.8171f, 198.77158f, (byte) 113, 0, 0); //восток
			super.spawnEventObject(255514, 2433.1382f, 1661.127f, 242.5877f, (byte) 115, 0, 0); //юг
			super.spawnEventObject(255515, 1485.8898f, 665.533f, 226.7431f, (byte) 48, 0, 0); //запад
		}, 5 * 60 * 1000);
	}
	
	protected void spawnShugoChest() {
		switch(Rnd.get(1, 33)) {
		case 1:
			ShugoChestSpawnService(229713, 718.52905f, 1449.4451f, 298.625f, (byte) 76, 30 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService(229713, 672.18414f, 1463.6113f, 299.79858f, (byte) 57, 30 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService(229713, 592.6279f, 1534.6427f, 304.62592f, (byte) 43, 30 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService(229713, 572.1744f, 1627.1571f, 315.67517f, (byte) 39, 30 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService(229713, 549.4255f, 1646.5105f, 320.00262f, (byte) 42, 30 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService(229713, 518.5054f, 1641.9769f, 320.5905f, (byte) 54, 30 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService(229713, 554.1075f, 1574.3204f, 315.2566f, (byte) 68, 30 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService(229713, 497.894f, 1570.3684f, 299.40466f, (byte) 56, 30 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService(229713, 429.56943f, 1559.3347f, 304.11032f, (byte) 64, 30 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService(229713, 434.56052f, 1489.168f, 300.64197f, (byte) 92, 30 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService(229713, 441.43652f, 1466.3368f, 299.30627f, (byte) 95, 30 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService(229713, 495.30142f, 1432.5427f, 306.26724f, (byte) 47, 30 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService(229713, 434.30356f, 1385.5016f, 294.8396f, (byte) 73, 30 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService(229713, 435.1257f, 1329.0323f, 302.69714f, (byte) 85, 30 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService(229713, 400.7036f, 1295.0564f, 308.25995f, (byte) 73, 30 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService(229713, 400.14682f, 1266.3885f, 309.57642f, (byte) 78, 30 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService(229713, 367.79013f, 1201.8419f, 308.37195f, (byte) 113, 30 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService(229713, 469.4941f, 1160.1599f, 305.42645f, (byte) 93, 30 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService(229713, 523.4833f, 1205.952f, 287.25f, (byte) 43, 30 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService(229713, 553.2917f, 1245.6055f, 289.65137f, (byte) 88, 30 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService(229713, 604.3996f, 1234.7307f, 287.25f, (byte) 9, 30 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService(229713, 720.3133f, 1420.1736f, 287.75f, (byte) 65, 30 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService(229713, 706.9074f, 1415.6003f, 287.125f, (byte) 86, 30 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService(229713, 725.73956f, 1342.715f, 288.08337f, (byte) 78, 30 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService(229713, 708.4574f, 1254.8594f, 296.6822f, (byte) 62, 30 * 60 * 1000);
			break;
		case 26:
			ShugoChestSpawnService(229713, 679.15796f, 1251.6891f, 287.25f, (byte) 102, 30 * 60 * 1000);
			break;
		case 27:
			ShugoChestSpawnService(229713, 607.1222f, 1259.3674f, 287.25f, (byte) 63, 30 * 60 * 1000);
			break;
		case 28:
			ShugoChestSpawnService(229713, 589.5579f, 1273.5931f, 289.36493f, (byte) 51, 30 * 60 * 1000);
			break;
		case 29:
			ShugoChestSpawnService(229713, 584.7912f, 1289.6335f, 288.95056f, (byte) 51, 30 * 60 * 1000);
			break;
		case 30:
			ShugoChestSpawnService(229713, 578.4391f, 1281.0162f, 291.52844f, (byte) 51, 30 * 60 * 1000);
			break;
		case 31:
			ShugoChestSpawnService(229713, 564.84766f, 1247.0647f, 289.78522f, (byte) 68, 30 * 60 * 1000);
			break;
		case 32:
			ShugoChestSpawnService(229713, 532.1241f, 1251.7578f, 291.57257f, (byte) 37, 30 * 60 * 1000);
			break;
		case 33:
			ShugoChestSpawnService(229713, 509.2697f, 1219.9504f, 287.25f, (byte) 70, 30 * 60 * 1000);
			break;
		}
	}

	protected void spawnShugoChest2() {
		switch(Rnd.get(1, 23)) {
		case 1:
			ShugoChestSpawnService2(229714, 1307.9263f, 2821.187f, 189.5474f, (byte) 118, 35 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService2(229714, 1222.7933f, 2777.8342f, 188.01273f, (byte) 73, 35 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService2(229714, 1117.9799f, 2784.2944f, 199.0869f, (byte) 75, 35 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService2(229714, 1091.1193f, 2831.9473f, 214.24326f, (byte) 52, 35 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService2(229714, 1071.0326f, 2849.9563f, 211.74136f, (byte) 47, 35 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService2(229714, 1294.2821f, 2950.8132f, 186.3161f, (byte) 37, 35 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService2(229714, 1247.5005f, 2973.2551f, 187.30046f, (byte) 57, 35 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService2(229714, 1213.5021f, 2958.871f, 186.6178f, (byte) 64, 35 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService2(229714, 1209.8889f, 2971.085f, 185.50694f, (byte) 58, 35 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService2(229714, 1184.6261f, 2937.7544f, 192.05965f, (byte) 88, 35 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService2(229714, 1173.7976f, 2897.3936f, 189.10112f, (byte) 68, 35 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService2(229714, 1174.031f, 2795.2312f, 192.59445f, (byte) 92, 35 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService2(229714, 1158.2181f, 2779.265f, 196.86136f, (byte) 107, 35 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService2(229714, 1223.3096f, 2750.9363f, 191.98541f, (byte) 109, 35 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService2(229714, 1279.1306f, 2742.54f, 193.09235f, (byte) 110, 35 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService2(229714, 1296.287f, 2761.2485f, 192.85762f, (byte) 5, 35 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService2(229714, 1338.0214f, 2774.5781f, 201.10089f, (byte) 2, 35 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService2(229714, 1381.7982f, 2835.4526f, 192.35522f, (byte) 6, 35 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService2(229714, 1424.2091f, 2847.8455f, 194.23305f, (byte) 8, 35 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService2(229714, 1407.5953f, 2938.9202f, 187.23161f, (byte) 56, 35 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService2(229714, 1347.9451f, 2925.5327f, 186.4917f, (byte) 70, 35 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService2(229714, 1255.9617f, 2849.9482f, 187.1218f, (byte) 62, 35 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService2(229714, 1285.5436f, 2872.546f, 185.60727f, (byte) 9, 35 * 60 * 1000);
			break;

		}
	}

	protected void spawnShugoChest3() {
		switch(Rnd.get(1, 30)) {
		case 1:
			ShugoChestSpawnService3(229715, 2502.3936f, 1914.6006f, 234.41125f, (byte) 30, 40 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService3(229715, 2447.1382f, 1922.1083f, 234.16632f, (byte) 71, 40 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService3(229715, 2438.4565f, 1918.1084f, 231.60736f, (byte) 76, 40 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService3(229715, 2336.47f, 1849.6576f, 234.2425f, (byte) 46, 40 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService3(229715, 2354.4087f, 1808.6023f, 234.58873f, (byte) 90, 40 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService3(229715, 2441.4492f, 1722.0311f, 236.84549f, (byte) 108, 40 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService3(229715, 2494.0745f, 1708.1239f, 225.50931f, (byte) 36, 40 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService3(229715, 2473.967f, 1747.5956f, 223.98297f, (byte) 88, 40 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService3(229715, 2470.8982f, 1757.1575f, 224.17418f, (byte) 37, 40 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService3(229715, 2478.8147f, 1821.304f, 219.15099f, (byte) 21, 40 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService3(229715, 2513.7139f, 1853.7653f, 218.84384f, (byte) 86, 40 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService3(229715, 2518.5754f, 1788.9211f, 212.63036f, (byte) 106, 40 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService3(229715, 2570.1816f, 1766.8234f, 222.36365f, (byte) 4, 40 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService3(229715, 2711.1055f, 1724.7217f, 224.44696f, (byte) 114, 40 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService3(229715, 2623.0676f, 1771.8899f, 207.88562f, (byte) 57, 40 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService3(229715, 2595.2183f, 1771.5763f, 210.27487f, (byte) 57, 40 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService3(229715, 2523.4673f, 1832.8988f, 207.12053f, (byte) 59, 40 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService3(229715, 2451.6272f, 1796.0917f, 223.46246f, (byte) 68, 40 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService3(229715, 2376.0735f, 1654.425f, 241.48163f, (byte) 70, 40 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService3(229715, 2373.5176f, 1632.3035f, 241.16635f, (byte) 84, 40 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService3(229715, 2378.286f, 1629.6608f, 241.40286f, (byte) 94, 40 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService3(229715, 2289.29f, 1620.9517f, 249.87405f, (byte) 61, 40 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService3(229715, 2217.999f, 1669.114f, 248.86087f, (byte) 63, 40 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService3(229715, 2221.3232f, 1676.8939f, 245.30524f, (byte) 55, 40 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService3(229715, 2219.7454f, 1721.6259f, 239.14838f, (byte) 16, 40 * 60 * 1000);
			break;
		case 26:
			ShugoChestSpawnService3(229715, 2215.92f, 1763.409f, 238.73119f, (byte) 40, 40 * 60 * 1000);
			break;
		case 27:
			ShugoChestSpawnService3(229715, 2207.9597f, 1786.7802f, 239.04762f, (byte) 38, 40 * 60 * 1000);
			break;
		case 28:
			ShugoChestSpawnService3(229715, 2213.268f, 1817.5345f, 237.71207f, (byte) 30, 40 * 60 * 1000);
			break;
		case 29:
			ShugoChestSpawnService3(229715, 2295.8875f, 1991.7747f, 231.81166f, (byte) 74, 40 * 60 * 1000);
			break;
		case 30:
			ShugoChestSpawnService3(229715, 2312.666f, 1936.1942f, 239.08337f, (byte) 44, 40 * 60 * 1000);
			break;
		}
	}

	protected void spawnShugoChest4() {
		switch(Rnd.get(1, 27)) {
		case 1:
			ShugoChestSpawnService4(229716, 1534.4844f, 665.1902f, 231.72966f, (byte) 92, 45 * 60 * 1000);
			break;
		case 2:
			ShugoChestSpawnService4(229716, 1469.2246f, 527.676f, 249.29036f, (byte) 70, 45 * 60 * 1000);
			break;
		case 3:
			ShugoChestSpawnService4(229716, 1371.4454f, 556.85864f, 247.5f, (byte) 61, 45 * 60 * 1000);
			break;
		case 4:
			ShugoChestSpawnService4(229716, 1331.9332f, 600.61536f, 252.98203f, (byte) 44, 45 * 60 * 1000);
			break;
		case 5:
			ShugoChestSpawnService4(229716, 1223.551f, 611.3651f, 246.5221f, (byte) 56, 45 * 60 * 1000);
			break;
		case 6:
			ShugoChestSpawnService4(229716, 1192.5208f, 670.90045f, 239.5f, (byte) 19, 45 * 60 * 1000);
			break;
		case 7:
			ShugoChestSpawnService4(229716, 1248.6989f, 804.668f, 239.07747f, (byte) 14, 45 * 60 * 1000);
			break;
		case 8:
			ShugoChestSpawnService4(229716, 1484.8633f, 655.36456f, 226.62025f, (byte) 113, 45 * 60 * 1000);
			break;
		case 9:
			ShugoChestSpawnService4(229716, 1565.2749f, 587.29114f, 251.02266f, (byte) 91, 45 * 60 * 1000);
			break;
		case 10:
			ShugoChestSpawnService4(229716, 1555.7483f, 406.34204f, 265.34796f, (byte) 26, 45 * 60 * 1000);
			break;
		case 11:
			ShugoChestSpawnService4(229716, 1487.7579f, 480.362f, 261.03027f, (byte) 117, 45 * 60 * 1000);
			break;
		case 12:
			ShugoChestSpawnService4(229716, 1478.1881f, 517.6195f, 252.19635f, (byte) 119, 45 * 60 * 1000);
			break;
		case 13:
			ShugoChestSpawnService4(229716, 1636.767f, 429.05316f, 259.00665f, (byte) 23, 45 * 60 * 1000);
			break;
		case 14:
			ShugoChestSpawnService4(229716, 1593.9838f, 545.3584f, 250.5401f, (byte) 38, 45 * 60 * 1000);
			break;
		case 15:
			ShugoChestSpawnService4(229716, 1443.2928f, 525.9911f, 243.79475f, (byte) 74, 45 * 60 * 1000);
			break;
		case 16:
			ShugoChestSpawnService4(229716, 1379.4247f, 669.3628f, 246.71736f, (byte) 35, 45 * 60 * 1000);
			break;
		case 17:
			ShugoChestSpawnService4(229716, 1341.778f, 731.34454f, 230.91454f, (byte) 66, 45 * 60 * 1000);
			break;
		case 18:
			ShugoChestSpawnService4(229716, 1203.5396f, 782.7788f, 248.40819f, (byte) 75, 45 * 60 * 1000);
			break;
		case 19:
			ShugoChestSpawnService4(229716, 1252.5093f, 667.07166f, 245.9297f, (byte) 78, 45 * 60 * 1000);
			break;
		case 20:
			ShugoChestSpawnService4(229716, 1389.1577f, 680.89514f, 248.6328f, (byte) 54, 45 * 60 * 1000);
			break;
		case 21:
			ShugoChestSpawnService4(229716, 1437.8319f, 848.4391f, 217.73242f, (byte) 45, 45 * 60 * 1000);
			break;
		case 22:
			ShugoChestSpawnService4(229716, 1439.7137f, 890.3962f, 220.4782f, (byte) 44, 45 * 60 * 1000);
			break;
		case 23:
			ShugoChestSpawnService4(229716, 1423.0535f, 908.0158f, 223.98257f, (byte) 60, 45 * 60 * 1000);
			break;
		case 24:
			ShugoChestSpawnService4(229716, 1520.8313f, 733.26276f, 229.5039f, (byte) 87, 45 * 60 * 1000);
			break;
		case 25:
			ShugoChestSpawnService4(229716, 1594.528f, 568.1506f, 257.67682f, (byte) 4, 45 * 60 * 1000);
			break;
		case 26:
			ShugoChestSpawnService4(229716, 1317.948f, 752.64185f, 232.84789f, (byte) 52, 45 * 60 * 1000);
			break;
		case 27:
			ShugoChestSpawnService4(229716, 1357.2435f, 853.4176f, 229.511f, (byte) 3, 45 * 60 * 1000);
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
		bossTask = ThreadPoolManager.getInstance().schedule(new Runnable() {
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
		bossTask = ThreadPoolManager.getInstance().schedule(new Runnable() {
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
		bossTask = ThreadPoolManager.getInstance().schedule(new Runnable() {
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
        hermitPos.add(new Point3D(530.2242f, 1440.3894f, 349.96762f));
        hermitPos.add(new Point3D(781.17487f, 1408.0303f, 326.36917f));
        hermitPos.add(new Point3D(1333.8629f, 2746.8916f, 231.11334f));
        hermitPos.add(new Point3D(1189.1154f, 2730.3376f, 238.68085f));
        hermitPos.add(new Point3D(2494.8508f, 1608.8405f, 342.401f));
        hermitPos.add(new Point3D(2579.0923f, 1636.9105f, 351.51215f));
        hermitPos.add(new Point3D(1698.489f, 479.2915f, 287.51175f));
        hermitPos.add(new Point3D(1345.4911f, 723.43134f, 251.5551f));
        hermitPos.add(new Point3D(1580.9525f, 2501.0474f, 269.36688f));
        hermitPos.add(new Point3D(1364.736f, 1762.8209f, 229.20557f));
        
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 479.39606f, 1487.4043f, 300.21277f, (byte) 6));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 736.0544f, 1494.2438f, 295.7466f, (byte) 0));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 713.1423f, 1327.6954f, 289.1999f, (byte) 93));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 796.04834f, 1255.4165f, 305.26862f, (byte) 117));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 930.57324f, 1214.4176f, 291.92056f, (byte) 6));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 976.263f, 1379.8723f, 284.125f, (byte) 31));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 808.37646f, 1424.2468f, 291.50732f, (byte) 58));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 688.1718f, 1375.1638f, 287.125f, (byte) 64));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 530.3662f, 1345.9552f, 287.25f, (byte) 66));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 484.9734f, 1214.9583f, 287.25f, (byte) 6));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1477.5338f, 2712.7117f, 201.2362f, (byte) 50));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1249.3768f, 2637.1565f, 215.25798f, (byte) 73));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1062.8153f, 2592.8137f, 232.42137f, (byte) 1));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1018.77856f, 2751.0874f, 227.87427f, (byte) 28));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1196.4138f, 2764.1064f, 192.3899f, (byte) 86));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1322.0632f, 2859.1572f, 187.5f, (byte) 18));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1234.3187f, 2954.7136f, 187.85983f, (byte) 71));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2520.78f, 1567.9614f, 260.96527f, (byte) 86));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2372.2512f, 1625.7482f, 242.25f, (byte) 65));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2406.9795f, 1836.7932f, 229.25f, (byte) 12));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2571.416f, 1763.7208f, 222.09204f, (byte) 6));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2677.8005f, 1643.2025f, 244.24924f, (byte) 96));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2584.115f, 1419.9414f, 258.11444f, (byte) 61));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 2407.2026f, 1452.2694f, 252.25f, (byte) 112));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1537.8335f, 922.2553f, 218.74515f, (byte) 73));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1334.0743f, 795.6636f, 224.20331f, (byte) 61));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1223.0403f, 654.50604f, 239.50177f, (byte) 94));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1372.1503f, 595.4526f, 248.3126f, (byte) 2));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1507.594f, 428.6356f, 265.7161f, (byte) 91));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1575.7958f, 276.1696f, 257.625f, (byte) 80));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1797.0929f, 282.14777f, 259.4607f, (byte) 25));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1745.4747f, 413.18695f, 264.6335f, (byte) 45));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1584.8484f, 544.8995f, 250.31558f, (byte) 35));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1847.4918f, 1934.4631f, 202.27641f, (byte) 16));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1824.8562f, 1910.2924f, 199.29704f, (byte) 45));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1450.4756f, 2026.1362f, 173.08258f, (byte) 81));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1263.0709f, 2107.986f, 187.05807f, (byte) 36));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1567.3022f, 2099.711f, 180.83139f, (byte) 1));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1625.5963f, 2071.801f, 188.30087f, (byte) 111));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1489.2174f, 2277.4158f, 171.0163f, (byte) 64));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1729.2666f, 2236.56f, 191.60333f, (byte) 117));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1797.4104f, 2375.0088f, 216.03795f, (byte) 36));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1424.1272f, 2269.712f, 206.45604f, (byte) 105));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1427.6162f, 2100.3987f, 174.80211f, (byte) 50));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1299.3837f, 2074.2578f, 183.76611f, (byte) 100));
        randomNpc3.addPosition(new WorldPosition(instance.getMapId(), 1878.9941f, 2326.801f, 209.84866f, (byte) 14));

        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 748.58905f, 1258.1105f, 300.398f, (byte) 115));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 976.3734f, 1241.1207f, 289.85165f, (byte) 13));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 817.0828f, 1407.4886f, 289.67572f, (byte) 25));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 613.8674f, 1472.1919f, 301.375f, (byte) 62));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 450.4774f, 1408.9415f, 295.92737f, (byte) 94));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1088.1941f, 2853.1177f, 208.16104f, (byte) 113));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1285.0884f, 2762.2056f, 191.51105f, (byte) 63));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1139.4215f, 2823.7986f, 195.60846f, (byte) 60));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1055.9121f, 2838.9028f, 213.77979f, (byte) 111));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1420.3077f, 2891.198f, 191.75f, (byte) 64));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2547.689f, 1630.7665f, 265.27847f, (byte) 52));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2372.47f, 1755.3873f, 239.61206f, (byte) 24));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2476.8762f, 1707.7043f, 228.0501f, (byte) 88));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2296.583f, 1617.8582f, 248.27455f, (byte) 100));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2506.1306f, 1393.6658f, 261.21216f, (byte) 68));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1516.849f, 687.0771f, 229.89955f, (byte) 25));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1390.2548f, 719.1225f, 225.35907f, (byte) 59));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1492.9958f, 504.92584f, 256.83566f, (byte) 95));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1821.7194f, 350.1942f, 267.05484f, (byte) 103));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1706.9401f, 283.21436f, 254.5f, (byte) 47));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1875.5713f, 1928.6454f, 205.17348f, (byte) 38));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1838.865f, 1938.4624f, 202.27641f, (byte) 31));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1785.5852f, 2058.1057f, 199.19724f, (byte) 74));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1384.4152f, 1955.7283f, 180.42537f, (byte) 81));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1727.8937f, 2030.4287f, 197.87512f, (byte) 35));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1545.8383f, 2279.4287f, 169.25f, (byte) 32));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 2057.7651f, 2207.693f, 260.28784f, (byte) 94));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1731.7144f, 2433.9053f, 212.88092f, (byte) 50));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1380.4023f, 2343.4756f, 212.35138f, (byte) 75));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1439.8363f, 1832.6091f, 186.69354f, (byte) 107));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1492.8416f, 1989.8844f, 173.41608f, (byte) 28));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1632.9971f, 2255.2185f, 183.0f, (byte) 55));
        randomNpc2.addPosition(new WorldPosition(instance.getMapId(), 1406.3511f, 2127.557f, 174.26997f, (byte) 29));

        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 592.53687f, 1380.0613f, 287.25f, (byte) 63));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 541.021f, 1192.5817f, 287.25f, (byte) 108));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 881.9979f, 1344.3662f, 299.54578f, (byte) 46));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1219.1947f, 2903.0356f, 186.23012f, (byte) 61));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1211.3765f, 2751.7092f, 191.0f, (byte) 54));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1031.8696f, 2742.5813f, 225.06049f, (byte) 91));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2391.5815f, 1671.0248f, 239.52615f, (byte) 103));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2544.115f, 1443.4009f, 260.32318f, (byte) 37));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 2503.1812f, 1744.2672f, 221.99072f, (byte) 64));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1623.087f, 397.14447f, 258.17117f, (byte) 42));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1541.3407f, 588.7041f, 244.4148f, (byte) 85));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1392.7367f, 640.137f, 245.6033f, (byte) 20));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1284.8485f, 729.26733f, 238.75792f, (byte) 76));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1849.0205f, 2037.5898f, 199.21565f, (byte) 36));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1878.0345f, 1962.9152f, 205.12239f, (byte) 115));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1868.387f, 1943.2686f, 205.12239f, (byte) 0));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1841.6528f, 1948.105f, 202.27641f, (byte) 109));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1863.1624f, 1990.6233f, 202.27641f, (byte) 74));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1868.6334f, 1977.1011f, 202.27641f, (byte) 54));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1792.0065f, 1920.029f, 199.26524f, (byte) 69));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1780.0314f, 1917.5825f, 199.26524f, (byte) 5));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1703.3525f, 2048.027f, 199.19724f, (byte) 63));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1777.4536f, 2068.6172f, 199.19724f, (byte) 15));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1292.8044f, 2045.6892f, 181.98058f, (byte) 42));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1284.3359f, 2039.579f, 181.125f, (byte) 91));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1552.2596f, 2213.4055f, 172.42838f, (byte) 34));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1538.0371f, 2370.046f, 195.73907f, (byte) 63));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1424.2068f, 2144.3503f, 175.97156f, (byte) 88));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1354.8837f, 1950.8563f, 182.17682f, (byte) 36));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1557.2136f, 1993.0795f, 177.89603f, (byte) 44));
        randomNpc1.addPosition(new WorldPosition(instance.getMapId(), 1692.5115f, 2134.014f, 168.5939f, (byte) 102));

        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1326.8633f, 2847.531f, 187.80396f, (byte) 1));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1113.746f, 2815.488f, 199.31076f, (byte) 1));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 479.11612f, 1282.8118f, 287.25f, (byte) 26));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 958.3294f, 1424.8809f, 287.26956f, (byte) 103));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 2357.6016f, 1836.5112f, 233.1969f, (byte) 103));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 2439.0432f, 1350.6031f, 263.5119f, (byte) 73));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1491.3342f, 792.9515f, 221.1966f, (byte) 109));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1623.1448f, 299.7247f, 257.78424f, (byte) 92));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1855.6453f, 2046.3594f, 199.21565f, (byte) 81));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1897.0845f, 1942.6287f, 206.51573f, (byte) 49));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1886.4681f, 1970.3142f, 205.12239f, (byte) 98));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1871.4784f, 1986.562f, 202.27641f, (byte) 83));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1788.0692f, 1910.6836f, 199.26524f, (byte) 34));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1692.4082f, 2022.5187f, 199.19725f, (byte) 110));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1740.3281f, 2071.0422f, 199.19724f, (byte) 86));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1732.774f, 1949.2959f, 199.19724f, (byte) 30));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1404.4017f, 2064.1833f, 178.11354f, (byte) 84));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1624.7753f, 1888.3038f, 185.46222f, (byte) 0));
        randomNpc.addPosition(new WorldPosition(instance.getMapId(), 1607.8473f, 1828.4977f, 194.125f, (byte) 9));


        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 554.28424f, 1430.9469f, 287.19455f, (byte) 51));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 751.6462f, 1388.6896f, 290.60175f, (byte) 16));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1025.938f, 1317.346f, 285.14264f, (byte) 69));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 653.12305f, 1257.1531f, 287.25f, (byte) 77));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 890.65247f, 1265.6409f, 286.06177f, (byte) 8));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 901.4345f, 1431.1969f, 285.9252f, (byte) 65));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1430.7338f, 2862.7483f, 192.80844f, (byte) 107));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1260.7063f, 2910.1895f, 186.09062f, (byte) 61));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1160.4354f, 2805.8313f, 191.36275f, (byte) 78));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1163.1168f, 2767.4324f, 199.32326f, (byte) 102));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1252.2368f, 2737.971f, 191.94328f, (byte) 108));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1214.2794f, 2534.9634f, 241.60838f, (byte) 105));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1063.9386f, 2742.8884f, 229.43732f, (byte) 20));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1193.1409f, 2690.584f, 214.302f, (byte) 25));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2478.6294f, 1835.3351f, 221.7941f, (byte) 24));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2375.058f, 1889.7101f, 232.09235f, (byte) 67));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2327.8525f, 1815.6682f, 236.59216f, (byte) 75));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2210.202f, 1816.9707f, 238.51385f, (byte) 70));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2244.8145f, 1669.6885f, 245.5f, (byte) 100));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2348.7441f, 1562.3619f, 248.60239f, (byte) 82));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2220.3984f, 1522.3777f, 255.45149f, (byte) 62));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2449.4434f, 1678.9869f, 246.22311f, (byte) 13));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2541.2332f, 1847.5768f, 205.7692f, (byte) 32));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2614.3542f, 1771.8259f, 209.52138f, (byte) 85));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 2639.7908f, 1441.565f, 247.6208f, (byte) 69));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1498.0079f, 677.4738f, 228.00099f, (byte) 6));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1397.2773f, 1010.45874f, 230.71533f, (byte) 63));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1368.1355f, 1163.4845f, 226.34277f, (byte) 58));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1225.9009f, 968.86206f, 227.18912f, (byte) 26));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1245.5283f, 1154.7236f, 233.75305f, (byte) 67));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1521.2269f, 504.03775f, 254.27129f, (byte) 89));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1416.2526f, 403.07474f, 272.4433f, (byte) 59));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1263.4968f, 648.47015f, 248.4036f, (byte) 80));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1630.9486f, 936.91785f, 243.09909f, (byte) 64));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1323.5217f, 840.6922f, 227.21152f, (byte) 11));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1812.453f, 813.88916f, 249.703f, (byte) 59));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1506.0875f, 814.4087f, 221.1104f, (byte) 43));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1287.7871f, 2088.46f, 184.65375f, (byte) 96));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1473.0266f, 1986.1111f, 180.67166f, (byte) 98));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1636.246f, 1835.6211f, 192.61794f, (byte) 91));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1548.3849f, 1535.0492f, 202.45189f, (byte) 74));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1319.4077f, 1620.7129f, 221.375f, (byte) 50));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1372.3174f, 1867.4993f, 176.72179f, (byte) 91));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1451.4363f, 2217.1042f, 195.92326f, (byte) 46));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1643.9487f, 2377.6267f, 198.375f, (byte) 117));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1740.3927f, 2199.3748f, 189.27454f, (byte) 76));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1660.9343f, 1956.332f, 199.2927f, (byte) 55));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1433.8203f, 2022.7777f, 173.47221f, (byte) 20));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1576.2075f, 2125.2837f, 181.7182f, (byte) 10));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1730.7056f, 2203.9812f, 189.24883f, (byte) 100));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1600.3533f, 1892.3478f, 175.92216f, (byte) 113));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1501.8584f, 2332.9368f, 199.56834f, (byte) 62));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1644.2935f, 2129.2737f, 178.07245f, (byte) 97));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1971.4883f, 2438.5896f, 244.92159f, (byte) 0));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1885.5277f, 2329.2043f, 211.53644f, (byte) 78));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1386.8368f, 2308.3125f, 211.4592f, (byte) 95));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1489.478f, 2185.7878f, 192.81586f, (byte) 101));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1510.5635f, 2041.7092f, 170.91022f, (byte) 86));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1622.8115f, 2193.9475f, 181.804f, (byte) 39));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1507.8926f, 2230.154f, 170.73454f, (byte) 53));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1538.1497f, 2111.585f, 180.92218f, (byte) 66));
        randomNpc6.addPosition(new WorldPosition(instance.getMapId(), 1253.1614f, 2077.5398f, 185.84624f, (byte) 13));

        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 469.98245f, 1273.4274f, 287.973f, (byte) 107));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 692.01886f, 1335.84f, 287.125f, (byte) 67));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 524.8001f, 1386.174f, 287.25f, (byte) 49));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 630.46277f, 1415.6989f, 286.77893f, (byte) 11));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 709.19855f, 1412.05f, 287.125f, (byte) 5));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 484.88867f, 1315.5046f, 287.25f, (byte) 70));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1319.4485f, 2533.0398f, 242.3455f, (byte) 49));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1001.1065f, 2644.3945f, 237.12018f, (byte) 93));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1218.6691f, 2703.493f, 213.82306f, (byte) 19));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2677.9053f, 1652.6763f, 241.61646f, (byte) 87));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2500.7603f, 1429.4419f, 263.37903f, (byte) 77));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 2391.1448f, 1314.0844f, 266.2952f, (byte) 81));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1683.7744f, 821.4269f, 237.8468f, (byte) 37));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1302.0739f, 710.3992f, 249.48454f, (byte) 100));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1507.1493f, 989.322f, 224.5108f, (byte) 11));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1393.6063f, 851.6414f, 224.8996f, (byte) 57));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1880.536f, 2018.5106f, 199.27672f, (byte) 5));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1774.1906f, 2318.204f, 205.16158f, (byte) 31));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1458.889f, 2355.9768f, 206.36403f, (byte) 76));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1357.6337f, 2387.2505f, 219.5542f, (byte) 29));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1418.047f, 2524.7983f, 238.0998f, (byte) 60));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1357.1901f, 1958.915f, 183.29001f, (byte) 64));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1411.4155f, 1996.7717f, 171.45976f, (byte) 30));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1694.2117f, 2315.0625f, 201.44682f, (byte) 44));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1695.6144f, 2121.9722f, 168.16277f, (byte) 41));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1529.4524f, 2247.6929f, 169.25f, (byte) 35));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1541.93f, 2275.308f, 169.25f, (byte) 21));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1517.201f, 2283.8455f, 169.25f, (byte) 53));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1606.1758f, 2057.2969f, 184.625f, (byte) 92));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1817.7777f, 2209.6926f, 213.51921f, (byte) 30));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1794.8945f, 2204.424f, 210.48682f, (byte) 15));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1577.5593f, 2335.337f, 201.69492f, (byte) 90));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1540.7843f, 2133.9153f, 184.38078f, (byte) 63));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1360.004f, 2096.9912f, 174.625f, (byte) 63));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1457.7716f, 2109.096f, 177.78995f, (byte) 116));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1491.772f, 1996.4471f, 172.76593f, (byte) 118));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1409.7411f, 2075.689f, 177.28888f, (byte) 72));
        randomNpc5.addPosition(new WorldPosition(instance.getMapId(), 1287.7771f, 2106.405f, 185.88893f, (byte) 77));

        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 686.2594f, 1260.7144f, 287.25f, (byte) 95));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1381.1482f, 2484.9307f, 241.24507f, (byte) 96));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 2375.123f, 1685.8639f, 241.34587f, (byte) 57));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 2418.2087f, 1753.7822f, 236.50056f, (byte) 24));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1759.5382f, 2016.1006f, 195.40114f, (byte) 77));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1735.6825f, 1949.8625f, 199.19724f, (byte) 82));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1767.8112f, 1933.3103f, 199.19722f, (byte) 88));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1828.348f, 1946.074f, 199.19724f, (byte) 118));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1855.4995f, 2000.9039f, 199.19724f, (byte) 0));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1867.5087f, 2005.9235f, 199.27672f, (byte) 92));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1246.9904f, 2092.7678f, 186.42299f, (byte) 58));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1425.2046f, 1885.8145f, 177.21426f, (byte) 111));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1400.4525f, 1834.6687f, 176.85239f, (byte) 92));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1383.4308f, 1839.077f, 176.9582f, (byte) 74));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1375.4448f, 1846.0101f, 177.08492f, (byte) 72));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1617.1532f, 1766.0223f, 202.6236f, (byte) 59));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1643.5593f, 2261.5308f, 184.55824f, (byte) 11));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1409.4994f, 2228.373f, 202.58633f, (byte) 94));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1548.3092f, 2250.3455f, 169.25f, (byte) 91));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1623.8981f, 2091.8767f, 185.7423f, (byte) 94));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1827.3997f, 2210.4026f, 212.625f, (byte) 42));
        randomNpc4.addPosition(new WorldPosition(instance.getMapId(), 1337.4178f, 1968.7179f, 185.03526f, (byte) 59));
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
		this.cancelPeriodicDamage(player);
		this.eventInfoService.sendTimer(player, true);
		if (player.isInGroup2() && player.getEventSettings().isOutcast()) {
			PlayerGroupService.removePlayer(player);
			this.onCancelBandit(player, true);
		} else if (player.getEventSettings().isBandit()) {
			this.onCancelBandit(player, false);
		}
		else if (player.getEventSettings().isOutcast()) {
			this.onCancelOutcast(player, true);
		}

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
	
	@Override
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
				super.spawnEventObject(255516, 1749.291f, 2012.2147f, 196.27295f, (byte) 53, 0, 0);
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
	
	private void onCancelOutcast(Player player, boolean group) {
		ForItSelfModeService.removeHermit(player);
		this.resPositionService.removeResPos(player);
		if (group) {
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player,
					new Object[] { "Режим Изгоя деактивирован.", " " });
			player.getEventSettings().setOutcast(false);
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