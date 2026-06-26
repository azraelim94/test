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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.configs.main.RewardsConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;


/**
 * @author WeRn
 *
 */
public class BGRewardsService {
	
	public static int get1MinuteWinAp() {
		return 20000;
	}
		
	// 1x1 Round
	public static void rewardForWinRound1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработано!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		GloryPointsService.getInstance().increase(player, getCount(player, 100));
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}
	
	public static  void rewardForLooseRound1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Ты сражался как зверь! Примерно как хомячок.","Defeat ... You fought like a beast! Like a hamster.");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	public static  void rewardForDrawRound1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойный противник, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}

	// 1x1 Survivor
	public static void rewardForWinSurvivor1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработано!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
		GloryPointsService.getInstance().increase(player, getCount(player, 50));
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 5));  //Cataclysm medal
	}
	
	public static  void rewardForLooseSurvivor1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Ты сражался как зверь! Примерно как хомячок.","Defeat ... You fought like a beast! Like a hamster.");
		AbyssPointsService.getInstance().increase(player, getCount(player, 20000));
		ItemService.addItem(player, 186000177, getCount(player, 20)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}
	
	public static void rewardForDrawSurvivor1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойный противник, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 20000));
		ItemService.addItem(player, 186000177, getCount(player, 20)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}
	
	// 2х2, 3х3 Round, KillCount
	public static void rewardForWinGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 120000));
		GloryPointsService.getInstance().increase(player, getCount(player, 120));
		ItemService.addItem(player, 186000177, getCount(player, 120)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 12));  //Cataclysm medal
	}
	
	public static  void rewardForLooseGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Вы сражались как звери! Примерно как хомячки.","Defeat ... you fought like beasts! Like hamsters.");
		AbyssPointsService.getInstance().increase(player, getCount(player, 40000));
		ItemService.addItem(player, 186000177, getCount(player, 40)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 4));  //Cataclysm medal
	}
	
	public static  void rewardForDrawGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойные противники, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 40000));
		ItemService.addItem(player, 186000177, getCount(player, 40)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 4));  //Cataclysm medal
	}

	// 2х2, 3х3 Survivor
	public static void rewardForWinGroupFast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 60000));
		GloryPointsService.getInstance().increase(player, getCount(player, 60));
		ItemService.addItem(player, 186000177, getCount(player, 60)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 6));  //Cataclysm medal
	}
	
	public static  void rewardForLooseGroupFast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Вы сражались как звери! Примерно как хомячки.","Defeat ... you fought like beasts! Like hamsters.");
		AbyssPointsService.getInstance().increase(player, getCount(player, 20000));
		ItemService.addItem(player, 186000177, getCount(player, 20)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}
	
	public static  void rewardForDrawGroupFast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойные противники, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 20000));
		ItemService.addItem(player, 186000177, getCount(player, 20)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}
	
    // Deathmatch x4
	public static void rewardForWinDeathmatchSmall(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ты победил, Молодец!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 80000));
		GloryPointsService.getInstance().increase(player, getCount(player, 80));
		ItemService.addItem(player, 186000177, getCount(player, 80)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 8));  //Cataclysm medal
	}
	
	public static  void rewardForLooseDeathmatchSmall(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Не в этот раз, тебя отправили на отдых!","Not this time, you were sent on vacation!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 25000));
		ItemService.addItem(player, 186000177, getCount(player, 25)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}
	
	public static  void rewardForDrawDeathmatchSmall(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойные противники, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 25000));
		ItemService.addItem(player, 186000177, getCount(player, 25)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 2));  //Cataclysm medal
	}

    // Deathmatch x6
	public static void rewardForWinDeathmatchMedium(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ты победил, Молодец!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		GloryPointsService.getInstance().increase(player, getCount(player, 100));
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}
	
	public static  void rewardForLooseDeathmatchMedium(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Не в этот раз, тебя отправили на отдых!","Not this time, you were sent on vacation!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	public static  void rewardForDrawDeathmatchMedium(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойные противники, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}

    // Deathmatch x8
	public static void rewardForWinDeathmatchBig(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ты победил, Молодец!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
		GloryPointsService.getInstance().increase(player, getCount(player, 150));
		ItemService.addItem(player, 186000177, getCount(player, 150)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 15));  //Cataclysm medal
	}
	
	public static  void rewardForLooseDeathmatchBig(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Не в этот раз, тебя отправили на отдых!","Not this time, you were sent on vacation!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 5));  //Cataclysm medal
	}
	
	public static  void rewardForDrawDeathmatchBig(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Достойные противники, правда?","Draw! A worthy opponent, right?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 5));  //Cataclysm medal
	}
	
	// 6x6 KillCount
	public static void rewardForWin6x6Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 200000));
		GloryPointsService.getInstance().increase(player, getCount(player, 200));
		ItemService.addItem(player, 186000177, getCount(player, 200)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 20));  //Cataclysm medal
	}
	
	public static  void rewardForLoose6x6Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000177, getCount(player, 70)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 7));  //Cataclysm medal
	}
	
	public static  void rewardForDraw6x6Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000177, getCount(player, 70)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 7));  //Cataclysm medal
	}

	// 6x6 Survivor
	public static void rewardForWin6x6Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		GloryPointsService.getInstance().increase(player, getCount(player, 100));
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}
	
	public static  void rewardForLoose6x6Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	public static  void rewardForDraw6x6Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	
	// 12x12 KillCount
	public static void rewardForWin12x12Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 300000));
		GloryPointsService.getInstance().increase(player, getCount(player, 300));
		ItemService.addItem(player, 186000177, getCount(player, 300)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 30));  //Cataclysm medal
	}
	
	public static  void rewardForLoose12x12Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}
	
	public static  void rewardForDraw12x12Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}

	// 12x12 Survivor
	public static void rewardForWin12x12Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
		GloryPointsService.getInstance().increase(player, getCount(player, 150));
		ItemService.addItem(player, 186000177, getCount(player, 150)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 15));  //Cataclysm medal
	}
	
	public static  void rewardForLoose12x12Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 50));  //Cataclysm medal
	}
	
	public static  void rewardForDraw12x12Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 50));  //Cataclysm medal
	}
	
	// 24x24 KillCount
	public static void rewardForWin24x24Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 400000));
		GloryPointsService.getInstance().increase(player, getCount(player, 400));
		ItemService.addItem(player, 186000177, getCount(player, 400)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 40));  //Cataclysm medal
	}
	
	public static  void rewardForLoose24x24Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 135000));
		ItemService.addItem(player, 186000177, getCount(player, 135)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 13));  //Cataclysm medal
	}
	
	public static  void rewardForDraw24x24Long(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 135000));
		ItemService.addItem(player, 186000177, getCount(player, 135)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 13));  //Cataclysm medal
	}

	// 24x24 Survivor
	public static void rewardForWin24x24Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Победа! Хорошо сработали!","Victory! Well done!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 200000));
		GloryPointsService.getInstance().increase(player, getCount(player, 200));
		ItemService.addItem(player, 186000177, getCount(player, 200)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 20));  //Cataclysm medal
	}
	
	public static  void rewardForLoose24x24Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Поражение... Не повезло с командой, да?","Defeat ... Bad luck with the team, huh?");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000177, getCount(player, 70)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 7));  //Cataclysm medal
	}
	
	public static  void rewardForDraw24x24Fast(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000177, getCount(player, 70)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 7));  //Cataclysm medal
	}
	

	// 1x1 Bloody
	public static void rewardForWinBloody1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ты победил на кровавой арене! Хорошая работа!","You have won the bloody arena! Good job!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		GloryPointsService.getInstance().increase(player, getCount(player, 100));
		ItemService.addItem(player, 186000180, getCount(player, 100)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 50)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 10));  //Cataclysm medal
	}
	
	public static  void rewardForLooseBloody1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ты проиграл...","Defeat ...");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000180, getCount(player, 35)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 15)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	public static  void rewardForDrawBloody1x1(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы ты победил!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 35000));
		ItemService.addItem(player, 186000180, getCount(player, 35)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 15)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 3));  //Cataclysm medal
	}
	
	// 3х3 Bloody
	public static void rewardForWinBloodyGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Вы победили на кровавой арене! Хорошо сработали!","You have won the bloody arena! Worked well!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 200000));
		GloryPointsService.getInstance().increase(player, getCount(player, 200));
		ItemService.addItem(player, 186000180, getCount(player, 200)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 100)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 12));  //Cataclysm medal
	}
	
	public static  void rewardForLooseBloodyGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Вы проиграли...","Defeat ...");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000180, getCount(player, 70)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 4));  //Cataclysm medal
	}
	
	public static  void rewardForDrawBloodyGroup(Player player) {
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Ничья! Хорошо, но лучше бы вы победили!","Draw! Okay, but you'd better win!");
		AbyssPointsService.getInstance().increase(player, getCount(player, 70000));
		ItemService.addItem(player, 186000180, getCount(player, 70)); //Bloody coin
		ItemService.addItem(player, 186000177, getCount(player, 35)); //Cataclysm coin
		ItemService.addItem(player, 186000175, getCount(player, 4));  //Cataclysm medal
	}	
	
	private static int getCount(Player player, int base) {
		if (player.isPremium()) {
			if (RewardsConfig.ENABLE_PREMONIUM_EVENT_BONUS)
				return Math.round(base * RewardsConfig.RATE_PREMONIUM_EVENT_BONUS);
			else
				return base;
		}
		else {
			if (RewardsConfig.ENABLE_EVENT_BONUS)
				return Math.round(base * RewardsConfig.RATE_EVENT_BONUS);
			else
				return base;
		}
	}	
}
