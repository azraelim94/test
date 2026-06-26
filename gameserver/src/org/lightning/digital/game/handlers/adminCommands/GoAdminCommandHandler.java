/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.adminCommands;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.models.WorldMapType;

/**
 * @author WeRn
 *
 */
@AdminCommandName("go")
public class GoAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			PacketSendUtility.sendMessage(player, "syntax //goto <location>");
			return;
		}
		
		StringBuilder sbDestination = new StringBuilder();
		for(String p : params)
			sbDestination.append(p + " ");
		
		String destination = sbDestination.toString().trim();
		
		/**
		 * Elysea
		 */
		// Sanctum
		if (destination.equalsIgnoreCase("Sanctum") ||  destination.equalsIgnoreCase("Элизиум")) 
			goTo(player, WorldMapType.SANCTUM.getId(), 1322, 1511, 568);
		// Kaisinel
		else if (destination.equalsIgnoreCase("Kaisinel") ||  destination.equalsIgnoreCase("Храм Кайсинеля")) 
			goTo(player, WorldMapType.KAISINEL.getId(), 2155, 1567, 1205);
		// Poeta
		else if (destination.equalsIgnoreCase("Poeta") ||  destination.equalsIgnoreCase("Фоэта")) 
			goTo(player, WorldMapType.POETA.getId(), 806, 1242, 119);
		else if (destination.equalsIgnoreCase("Melponeh") ||  destination.equalsIgnoreCase("Лагерь Мельфоне")) 
			goTo(player, WorldMapType.POETA.getId(), 426, 1740, 119);
		// Verteron
		else if (destination.equalsIgnoreCase("Verteron") ||  destination.equalsIgnoreCase("Бертрон")) 
			goTo(player, WorldMapType.VERTERON.getId(), 1643, 1500, 119);
		else if (destination.equalsIgnoreCase("Cantas") || destination.equalsIgnoreCase("Побережье Кантас"))
			goTo(player, WorldMapType.VERTERON.getId(), 2384, 788, 102);
		else if (destination.equalsIgnoreCase("Ardus") || destination.equalsIgnoreCase("Храм Эльдес"))
			goTo(player, WorldMapType.VERTERON.getId(), 2333, 1817, 193);
		else if (destination.equalsIgnoreCase("Pilgrims") || destination.equalsIgnoreCase("Пристанище странника"))
			goTo(player, WorldMapType.VERTERON.getId(), 2063, 2412, 274);
		else if (destination.equalsIgnoreCase("Tolbas") || destination.equalsIgnoreCase("Деревня Тольбас"))
			goTo(player, WorldMapType.VERTERON.getId(), 1291, 2206, 142);
		// Eltnen
		else if (destination.equalsIgnoreCase("Eltnen") ||  destination.equalsIgnoreCase("Элтенен")) 
			goTo(player, WorldMapType.ELTNEN.getId(), 343, 2724, 264);
		else if (destination.equalsIgnoreCase("Golden") || destination.equalsIgnoreCase("Лагерь золотой ветви"))
			goTo(player, WorldMapType.ELTNEN.getId(), 688, 431, 332);
		else if (destination.equalsIgnoreCase("Eltnen Observatory") ||  destination.equalsIgnoreCase("Башня Элтенена")) 
			goTo(player, WorldMapType.ELTNEN.getId(), 1779, 883, 422);
		else if (destination.equalsIgnoreCase("Novan") ||  destination.equalsIgnoreCase("Пограничная застава руин")) 
			goTo(player, WorldMapType.ELTNEN.getId(), 947, 2215, 252);
		else if (destination.equalsIgnoreCase("Agairon") ||  destination.equalsIgnoreCase("Деревня Акейрон")) 
			goTo(player, WorldMapType.ELTNEN.getId(), 1921, 2045, 361);
		else if (destination.equalsIgnoreCase("Kuriullu") ||  destination.equalsIgnoreCase("Скалы Кириул")) 
			goTo(player, WorldMapType.ELTNEN.getId(), 2411, 2724, 361);
		// Theobomos
		else if (destination.equalsIgnoreCase("Theobomos") ||  destination.equalsIgnoreCase("Теобомос")) 
			goTo(player, WorldMapType.THEOBOMOS.getId(), 1398, 1557, 31);
		else if (destination.equalsIgnoreCase("Jamanok") || destination.equalsIgnoreCase("Таверна Джаманок"))
			goTo(player, WorldMapType.THEOBOMOS.getId(), 458, 1257, 127);
		else if (destination.equalsIgnoreCase("Meniherk") ||  destination.equalsIgnoreCase("Лагерь гильдии Мэйварин")) 
			goTo(player, WorldMapType.THEOBOMOS.getId(), 1396, 1560, 31);
		else if (destination.equalsIgnoreCase("obsvillage") ||  destination.equalsIgnoreCase("Аванпост Теобомоса")) 
			goTo(player, WorldMapType.THEOBOMOS.getId(), 2234, 2284, 50);
		else if (destination.equalsIgnoreCase("Josnack") ||  destination.equalsIgnoreCase("Лагерь Пигмалиона")) 
			goTo(player, WorldMapType.THEOBOMOS.getId(), 901, 2774, 62);
		else if (destination.equalsIgnoreCase("Anangke") ||  destination.equalsIgnoreCase("Зона раскопок мэйварин в Нанкэ")) 
			goTo(player, WorldMapType.THEOBOMOS.getId(), 2681, 847, 138);
		// Heiron
		else if (destination.equalsIgnoreCase("Heiron") ||  destination.equalsIgnoreCase("Интердика")) 
			goTo(player, WorldMapType.HEIRON.getId(), 2540, 343, 411);
		else if (destination.equalsIgnoreCase("Heiron Observatory") ||  destination.equalsIgnoreCase("Башня Интердики")) 
			goTo(player, WorldMapType.HEIRON.getId(), 1423, 1334, 175);
		else if (destination.equalsIgnoreCase("Senemonea") ||  destination.equalsIgnoreCase("Лагерь Сенемонии")) 
			goTo(player, WorldMapType.HEIRON.getId(), 971, 686, 135);
		else if (destination.equalsIgnoreCase("Jeiaparan") ||  destination.equalsIgnoreCase("Деревня Юфросин")) 
			goTo(player, WorldMapType.HEIRON.getId(), 1635, 2693, 115);
		else if (destination.equalsIgnoreCase("Changarnerk") ||  destination.equalsIgnoreCase("Лагерь Ченгарун")) 
			goTo(player, WorldMapType.HEIRON.getId(), 916, 2256, 157);
		else if (destination.equalsIgnoreCase("Kishar") ||  destination.equalsIgnoreCase("Смотровая вышка Кишарты")) 
			goTo(player, WorldMapType.HEIRON.getId(), 1999, 1391, 118);
		else if (destination.equalsIgnoreCase("Arbolu") ||  destination.equalsIgnoreCase("Деревня Фасерта")) 
			goTo(player, WorldMapType.HEIRON.getId(), 170, 1662, 120);
			
		
		/**
		 * Asmodae
		 */
		// Pandaemonium
		else if  (destination.equalsIgnoreCase("Pandaemonium") ||  destination.equalsIgnoreCase("Пандемониум")) 
			goTo(player, WorldMapType.PANDAEMONIUM.getId(), 1679, 1400, 195);
		// Marchutran
		else if (destination.equalsIgnoreCase("Marchutan") ||  destination.equalsIgnoreCase("Храм Маркутана")) 
			goTo(player, WorldMapType.MARCHUTAN.getId(), 1557, 1429, 266);
		// Ishalgen
		else if (destination.equalsIgnoreCase("Ishalgen") ||  destination.equalsIgnoreCase("Исхальген")) 
			goTo(player, WorldMapType.ISHALGEN.getId(), 529, 2449, 281);
		else if (destination.equalsIgnoreCase("Anturoon") ||  destination.equalsIgnoreCase("Застава Антрона")) 
			goTo(player, WorldMapType.ISHALGEN.getId(), 940, 1707, 259);
		// Altgard
		else if (destination.equalsIgnoreCase("Altgard") ||  destination.equalsIgnoreCase("Альтгард")) 
			goTo(player, WorldMapType.ALTGARD.getId(), 1748, 1807, 254);
		else if (destination.equalsIgnoreCase("Basfelt") ||  destination.equalsIgnoreCase("Деревня Пасфельт")) 
			goTo(player, WorldMapType.ALTGARD.getId(), 1903, 696, 260);
		else if (destination.equalsIgnoreCase("Trader") ||  destination.equalsIgnoreCase("Порт негоциантов")) 
			goTo(player, WorldMapType.ALTGARD.getId(), 2680, 1024, 311);
		else if (destination.equalsIgnoreCase("Impetusiom") ||  destination.equalsIgnoreCase("Сердце Имфетиуса")) 
			goTo(player, WorldMapType.ALTGARD.getId(), 2643, 1658, 324);
		else if (destination.equalsIgnoreCase("Altgard Observatory") ||  destination.equalsIgnoreCase("Башня Альтгарда")) 
			goTo(player, WorldMapType.ALTGARD.getId(), 1468, 2560, 299);
		// Morheim
		else if (destination.equalsIgnoreCase("Morheim") ||  destination.equalsIgnoreCase("Морхейм")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 308, 2274, 449);
		else if (destination.equalsIgnoreCase("Desert") ||  destination.equalsIgnoreCase("Лагерь Соляной пустыни")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 634, 900, 360);
		else if (destination.equalsIgnoreCase("Slag") ||  destination.equalsIgnoreCase("Исследовательская база на вулкане")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 1772, 1662, 197);
		else if (destination.equalsIgnoreCase("Kellan") ||  destination.equalsIgnoreCase("Хижина Гондальфуна")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 1070, 2486, 239);
		else if (destination.equalsIgnoreCase("Alsig") ||  destination.equalsIgnoreCase("Деревня Иральсига")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 2387, 1742, 102);
		else if (destination.equalsIgnoreCase("Morheim Observatory") ||  destination.equalsIgnoreCase("Башня Морхейма")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 2794, 1122, 171);
		else if (destination.equalsIgnoreCase("Halabana") ||  destination.equalsIgnoreCase("Застава повстанцев")) 
			goTo(player, WorldMapType.MORHEIM.getId(), 2346, 2219, 127);
		// Brusthonin
		else if (destination.equalsIgnoreCase("Brusthonin") ||  destination.equalsIgnoreCase("Брустхонин")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 2917, 2421, 15);
		else if (destination.equalsIgnoreCase("Baltasar") ||  destination.equalsIgnoreCase("Поселение Вальтазара")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 1413, 2013, 51);
		else if (destination.equalsIgnoreCase("Bollu") ||  destination.equalsIgnoreCase("Пост Иоллу")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 840, 2016, 307);
		else if (destination.equalsIgnoreCase("Edge") ||  destination.equalsIgnoreCase("Исследовательская база в каньоне")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 1523, 374, 231);
		else if (destination.equalsIgnoreCase("Bubu") ||  destination.equalsIgnoreCase("Поселение бум-бумов")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 526, 848, 76);
		else if (destination.equalsIgnoreCase("Settlers") ||  destination.equalsIgnoreCase("Лагерь поселенцев")) 
			goTo(player, WorldMapType.BRUSTHONIN.getId(), 2917, 2417, 15);
		// Beluslan
		else if (destination.equalsIgnoreCase("Beluslan") ||  destination.equalsIgnoreCase("Белуслан")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 398, 400, 222);
		else if (destination.equalsIgnoreCase("Besfer") ||  destination.equalsIgnoreCase("Деревня беженцев")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 533, 1866, 262);
		else if (destination.equalsIgnoreCase("Kidorun") ||  destination.equalsIgnoreCase("Лагерь Кидорун")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 1243, 819, 260);
		else if (destination.equalsIgnoreCase("Red Mane") ||  destination.equalsIgnoreCase("Деревня красной гривы")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 2358, 1241, 470);
		else if (destination.equalsIgnoreCase("Kistenian") ||  destination.equalsIgnoreCase("Лагерь даэвов огня")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 1942, 513, 412);
		else if (destination.equalsIgnoreCase("Hoarfrost") ||  destination.equalsIgnoreCase("Убежище Снежного хвоста")) 
			goTo(player, WorldMapType.BELUSLAN.getId(), 2431, 2063, 579);
		
		/**
		 * Balaurea
		 */
		// Inggison
		else if (destination.equalsIgnoreCase("Inggison") ||  destination.equalsIgnoreCase("Ингисон")) 
			goTo(player, WorldMapType.INGGISON.getId(), 1335, 276, 590);
		else if (destination.equalsIgnoreCase("Ufob") ||  destination.equalsIgnoreCase("Пост подземной крепости")) 
			goTo(player, WorldMapType.INGGISON.getId(), 382, 951, 460);
		else if (destination.equalsIgnoreCase("Soteria") ||  destination.equalsIgnoreCase("Деревня Сотерии")) 
			goTo(player, WorldMapType.INGGISON.getId(), 2713, 1477, 382);
		else if (destination.equalsIgnoreCase("Hanarkand") ||  destination.equalsIgnoreCase("Застава Ханарканда")) 
			goTo(player, WorldMapType.INGGISON.getId(), 1892, 1748, 327);
		// Gelkmaros
		else if (destination.equalsIgnoreCase("Gelkmaros") ||  destination.equalsIgnoreCase("Келькамарос")) 
			goTo(player, WorldMapType.GELKMAROS.getId(), 1763, 2911, 554);
		else if (destination.equalsIgnoreCase("Subterranea") ||  destination.equalsIgnoreCase("Застава подземного города")) 
			goTo(player, WorldMapType.GELKMAROS.getId(), 2503, 2147, 464);
		else if (destination.equalsIgnoreCase("Rhonnam") ||  destination.equalsIgnoreCase("Деревня беженцев Ромбуса")) 
			goTo(player, WorldMapType.GELKMAROS.getId(), 845, 1737, 354);
		// Silentera
		else if (destination.equalsIgnoreCase("Silentera") ||  destination.equalsIgnoreCase("Тоннель Силентера")) 
			goTo(player, 600010000, 583, 767, 300);
		
		/**
		 * Abyss
		 */
		else if (destination.equalsIgnoreCase("Reshanta") ||  destination.equalsIgnoreCase("Арэшурат")) 
			goTo(player, WorldMapType.RESHANTA.getId(), 951, 936, 1667);
		else if (destination.equalsIgnoreCase("Abyss 1") ||  destination.equalsIgnoreCase("Цитадель Теминона")) 
			goTo(player, WorldMapType.RESHANTA.getId(), 2867, 1034, 1528);
		else if (destination.equalsIgnoreCase("Abyss 2") ||  destination.equalsIgnoreCase("Цитадель Фримума")) 
			goTo(player, WorldMapType.RESHANTA.getId(), 1078, 2839, 1636);
		else if (destination.equalsIgnoreCase("Abyss 3") ||  destination.equalsIgnoreCase("Восточный осколок Ратесерана")) 
			goTo(player, WorldMapType.RESHANTA.getId(), 1596, 2952, 2943);
		else if (destination.equalsIgnoreCase("Abyss 4") ||  destination.equalsIgnoreCase("Западный осколок Ратесерана")) 
			goTo(player, WorldMapType.RESHANTA.getId(), 2054, 660, 2843);
		else if (destination.equalsIgnoreCase("Eye of Reshanta") ||destination.equalsIgnoreCase("Око бездны"))
			goTo(player, WorldMapType.RESHANTA.getId(), 1979, 2114, 2291);
		else if (destination.equalsIgnoreCase("Divine Fortress") || destination.equalsIgnoreCase("Крепость Святости"))
			goTo(player, WorldMapType.RESHANTA.getId(), 2130, 1925, 2322);

		/**
		 * Instances
		 */
		else if (destination.equalsIgnoreCase("Haramel") ||  destination.equalsIgnoreCase("Харамель")) 
			goTo(player, 300200000, 176, 21, 144);
		else if (destination.equalsIgnoreCase("Nochsana") || destination.equalsIgnoreCase("Тренировочный лагерь Насан"))
			goTo(player, 300030000, 513, 668, 331);
		else if (destination.equalsIgnoreCase("Arcanis") || destination.equalsIgnoreCase("Внутри храма Арканис"))
			goTo(player, 320050000, 177, 229, 536);
		else if (destination.equalsIgnoreCase("Fire Temple") ||destination.equalsIgnoreCase("Святилище Огня"))
			goTo(player, 320100000, 144, 312, 123);
		else if (destination.equalsIgnoreCase("Kromede") || destination.equalsIgnoreCase("Кошмар"))
			goTo(player, 300230000, 248, 244, 189);
		// Steel Rake
		else if (destination.equalsIgnoreCase("Steel Rake") || destination.equalsIgnoreCase("Корабль Стальной Плавник"))
			goTo(player, 300100000, 237, 506, 948);
		else if (destination.equalsIgnoreCase("Steel Rake Lower") || destination.equalsIgnoreCase("Корабль Стальной Плавник низ"))
			goTo(player, 300100000, 283, 453, 903);
		else if (destination.equalsIgnoreCase("Steel Rake Middle") || destination.equalsIgnoreCase("Корабль Стальной плавник середина"))
			goTo(player, 300100000, 283, 453, 953);
		else if (destination.equalsIgnoreCase("Indratu") || destination.equalsIgnoreCase("Крепость Индрата"))
			goTo(player, 310090000, 562, 335, 1015);
		else if (destination.equalsIgnoreCase("Azoturan") || destination.equalsIgnoreCase("Крепость Аджотуран"))
			goTo(player, 310100000, 458, 428, 1039);
		else if (destination.equalsIgnoreCase("Bio Lab") || destination.equalsIgnoreCase("Секретная лаборатория повстанцев"))
			goTo(player, 310050000, 225, 244, 133);
		else if (destination.equalsIgnoreCase("Adma") || destination.equalsIgnoreCase("Форт Адма"))
			goTo(player, 320130000, 450, 200, 168);
		else if (destination.equalsIgnoreCase("Alquimia") || destination.equalsIgnoreCase("Лаборатория Альквимии"))
			goTo(player, 320110000, 603, 527, 200);
		else if (destination.equalsIgnoreCase("Draupnir") || destination.equalsIgnoreCase("Пещера Драубнир"))
			goTo(player, 320080000, 491, 373, 622);
		else if (destination.equalsIgnoreCase("Theobomos Lab") || destination.equalsIgnoreCase("Лаборатория Теобомоса"))
			goTo(player, 310110000, 477, 201, 170);
		else if (destination.equalsIgnoreCase("Dark Poeta") || destination.equalsIgnoreCase("Фоэта Тьмы"))
			goTo(player, 300040000, 1214, 412, 140);
		// Lower Abyss
		else if (destination.equalsIgnoreCase("Sulfur") || destination.equalsIgnoreCase("Гнездо серного дерева"))
			goTo(player, 300060000, 462, 345, 163);
		else if (destination.equalsIgnoreCase("Right Wing") || destination.equalsIgnoreCase("Тень правого крыла"))
			goTo(player, 300090000, 263, 386, 103);
		else if (destination.equalsIgnoreCase("Left Wing") || destination.equalsIgnoreCase("Тень левого крыла"))
			goTo(player, 300080000, 672, 606, 321);
		// Upper Abyss
		else if (destination.equalsIgnoreCase("Asteria Chamber") ||  destination.equalsIgnoreCase("Пропасть Астерии")) 
			goTo(player, 300050000, 469, 568, 202);
		else if (destination.equalsIgnoreCase("Miren Chamber")  ||  destination.equalsIgnoreCase("Ра-Мирэн")) 
			goTo(player, 300130000, 527, 120, 176);
		else if (destination.equalsIgnoreCase("Miren Legion Barracks") ||  destination.equalsIgnoreCase("Форт Ра-Мирэна легион")) 
			goTo(player, 301250000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Miren Barracks") ||  destination.equalsIgnoreCase("Форт Ра-Мирэна")) 
			goTo(player, 301290000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Kysis Chamber") ||  destination.equalsIgnoreCase("Ткисас")) 
			goTo(player, 300120000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Kysis Legion Barracks") ||  destination.equalsIgnoreCase("Форт Ткисаса легион")) 
			goTo(player, 301240000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Kysis Barracks") ||  destination.equalsIgnoreCase("Форт Ткисаса")) 
			goTo(player, 301280000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Krotan Chamber") ||  destination.equalsIgnoreCase("Кротан")) 
			goTo(player, 300140000, 528, 109, 176);
		else if (destination.equalsIgnoreCase("Krotan Legion Barracks") ||  destination.equalsIgnoreCase("Форт Кротана легион")) 
			goTo(player, 301260000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Krotan Barracks") ||  destination.equalsIgnoreCase("Форт Кротана")) 
			goTo(player, 301300000, 528, 121, 176);
		else if (destination.equalsIgnoreCase("Roah Chamber") ||  destination.equalsIgnoreCase("Подземелье крепости Ру")) 
			goTo(player, 300070000, 504, 396, 94);
		// Divine
		else if (destination.equalsIgnoreCase("Abyssal Splinter") || destination.equalsIgnoreCase("Руины хаоса"))
			goTo(player, 300220000, 704, 153, 453);
		else if (destination.equalsIgnoreCase("Unstable Abyssal Splinter") || destination.equalsIgnoreCase("Разрушенные руины хаоса"))
			goTo(player, 300600000, 704, 153, 453);
		else if (destination.equalsIgnoreCase("Dredgion") ||  destination.equalsIgnoreCase("Дерадикон")) 
			goTo(player, 300110000, 414, 193, 431);
		else if (destination.equalsIgnoreCase("Chantra") || destination.equalsIgnoreCase("Дерадикон Джантры"))
			goTo(player, 300210000, 414, 193, 431);
		else if (destination.equalsIgnoreCase("Terath") || destination.equalsIgnoreCase("Дерадикон Садх"))
			goTo(player, 300440000, 414, 193, 431);
		else if (destination.equalsIgnoreCase("Taloc") || destination.equalsIgnoreCase("Внутрення часть Каспара"))
			goTo(player, 300190000, 200, 214, 1099);
		// Udas
		else if (destination.equalsIgnoreCase("Udas") || destination.equalsIgnoreCase("Храм Удас"))
			goTo(player, 300150000, 637, 657, 134);
		else if (destination.equalsIgnoreCase("Udas Lower") || destination.equalsIgnoreCase("Подземелье храма Удас"))
			goTo(player, 300160000, 1146, 277, 116);
		else if (destination.equalsIgnoreCase("Beshmundir") || destination.equalsIgnoreCase("BT") || destination.equalsIgnoreCase("Храм Пхасумандир"))
			goTo(player, 300170000, 1477, 237, 243);
		// Padmaraska Cave
		else if (destination.equalsIgnoreCase("Padmarashka Cave") ||  destination.equalsIgnoreCase("Пещера Мариссы")) 
			goTo(player, 320150000, 385, 506, 66);
		// 4.0 Instances
		else if (destination.equalsIgnoreCase("Sauro") || destination.equalsIgnoreCase("База Сауро"))
			goTo(player, 301130000, 640.7884f, 174.29156f, 195.625f);
		else if (destination.equalsIgnoreCase("Eternal Bastion") || destination.equalsIgnoreCase("Неприступный Бастион"))
			goTo(player, 300540000, 745.86206f, 291.18323f, 233.7940f);
		else if (destination.equalsIgnoreCase("Danuar Mysticarium") || destination.equalsIgnoreCase("Запечатанный храм Знаний"))
			goTo(player, 300480000, 184.35f, 121.3f, 231.3f);
		else if (destination.equalsIgnoreCase("Legion Danuar Mysticarium") || destination.equalsIgnoreCase("Запечатанный храм знаний легион"))
			goTo(player, 301190000, 184.35f, 121.3f, 231.3f);
		else if (destination.equalsIgnoreCase("Void Cube") || destination.equalsIgnoreCase("VC"))
			goTo(player, 300580000, 183.08714f, 261.59024f, 310.0941f);
		else if (destination.equalsIgnoreCase("Legion Void Cube") || destination.equalsIgnoreCase("LVC"))
			goTo(player, 301180000, 183.08714f, 261.59024f, 310.0941f);
		else if (destination.equalsIgnoreCase("Ophidan Bridge") || destination.equalsIgnoreCase("OB"))
			goTo(player, 300590000, 755.41864f, 560.617f, 572.9637f);
		else if (destination.equalsIgnoreCase("Idgel Research Center") || destination.equalsIgnoreCase("IRC"))
			goTo(player, 300530000,560.5229f, 508.58438f, 102.67931f);
		else if (destination.equalsIgnoreCase("Legion Idgel Research Center") || destination.equalsIgnoreCase("LIRC"))
			goTo(player, 301170000,560.5229f, 508.58438f, 102.67931f);
		else if (destination.equalsIgnoreCase("Danuar Reliquary") || destination.equalsIgnoreCase("Рунадиум"))
			goTo(player, 301110000, 256.60f, 257.99f, 241.78f);
                else if (destination.equalsIgnoreCase("Danuar Sanctuary") || destination.equalsIgnoreCase("Отвоеванное прибежище Рунов"))
			goTo(player, 301140000, 388.66f, 1185.07f, 55.31f);
		else if (destination.equalsIgnoreCase("Idgel Research Center Legion") || destination.equalsIgnoreCase("IRCL"))
			goTo(player, 301170000,560.5229f, 508.58438f, 102.67931f);
		else if (destination.equalsIgnoreCase("Nightmare Circus") || destination.equalsIgnoreCase("Цирк Ликибуки"))
			goTo(player, 301160000, 467.64f, 568.34f, 201.67f);
		else if (destination.equalsIgnoreCase("Kamar Battlefield") || destination.equalsIgnoreCase("Поле битвы Камара"))
			goTo(player, 301120000, 1329, 1501, 593);
		// 4.5 instances
		else if (destination.equalsIgnoreCase("Engulfed Ophidian Bridge") || destination.equalsIgnoreCase("Тоннель Йормунганда"))
			goTo(player, 301210000, 753, 532, 577);
		else if (destination.equalsIgnoreCase("Iron Wall Warfront") || destination.equalsIgnoreCase("IWW") || destination.equalsIgnoreCase("Неприступная Твердыня"))
			goTo(player, 301220000, 550, 477, 213);
		else if (destination.equalsIgnoreCase("Lucky Ophidian Bridge") || destination.equalsIgnoreCase("LOB") || destination.equalsIgnoreCase("Нестабильный мост Йормунганда"))
			goTo(player, 301320000, 750, 554, 574);
		else if (destination.equalsIgnoreCase("Lucky Danuar Reliquary") || destination.equalsIgnoreCase("LDR") || destination.equalsIgnoreCase("Lucky Danuar"))
			goTo(player, 301320000, 750, 554, 574);
		else if (destination.equalsIgnoreCase("Illuminary Obelisk") || destination.equalsIgnoreCase("Защитная башня Рунов"))
			goTo(player, 301230000, 322.38f, 324.47f, 405.49997f);
		
		/**
		 * Quest Instance Maps
		 */
		// TODO : Changer id maps
		else if (destination.equalsIgnoreCase("Karamatis 0") ||  destination.equalsIgnoreCase("Караматис 1")) 
			goTo(player, 310010000, 221, 250, 206);
		else if (destination.equalsIgnoreCase("Karamatis 1") ||  destination.equalsIgnoreCase("Караматис 2")) 
			goTo(player, 310020000, 312, 274, 206);
		else if (destination.equalsIgnoreCase("Karamatis 2") ||  destination.equalsIgnoreCase("Караматис 3")) 
			goTo(player, 310120000, 221, 250, 206);
		else if (destination.equalsIgnoreCase("Aerdina") ||  destination.equalsIgnoreCase("Аэрдина")) 
			goTo(player, 310030000, 275, 168, 205);
		else if (destination.equalsIgnoreCase("Geranaia") ||  destination.equalsIgnoreCase("Геранайя")) 
			goTo(player, 310040000, 275, 168, 205);
		// Stigma quest
		else if (destination.equalsIgnoreCase("Sliver") || destination.equalsIgnoreCase("Остров Тьмы"))
			goTo(player, 310070000, 247, 249, 1392);
		else if (destination.equalsIgnoreCase("Space") || destination.equalsIgnoreCase("Обитель судьбы"))
			goTo(player, 320070000, 246, 246, 125);
		else if (destination.equalsIgnoreCase("Ataxiar 1") ||  destination.equalsIgnoreCase("Нарзас 1")) 
			goTo(player, 320010000, 221, 250, 206);
		else if (destination.equalsIgnoreCase("Ataxiar 2") ||  destination.equalsIgnoreCase("Нарзас 2")) 
			goTo(player, 320020000, 221, 250, 206);
		else if (destination.equalsIgnoreCase("Bregirun") ||  destination.equalsIgnoreCase("Брегирун")) 
			goTo(player, 320030000, 275, 168, 205);
		else if (destination.equalsIgnoreCase("Nidalber") ||  destination.equalsIgnoreCase("Нидальбер")) 
			goTo(player, 320040000, 275, 168, 205);
		
		/**
		 * Arenas
		 */
		else if (destination.equalsIgnoreCase("Sanctum Arena") ||  destination.equalsIgnoreCase("Подземная арена Элизиума")) 
			goTo(player, 310080000, 275, 242, 159);
		else if (destination.equalsIgnoreCase("Triniel Arena") ||  destination.equalsIgnoreCase("Подземная арена Триниэль")) 
			goTo(player, 320090000, 275, 239, 159);
		// Empyrean Crucible
		else if (destination.equalsIgnoreCase("Crucible 1-0"))
			goTo(player, 300300000, 380, 350, 95);
		else if (destination.equalsIgnoreCase("Crucible 1-1"))
			goTo(player, 300300000, 346, 350, 96);
		else if (destination.equalsIgnoreCase("Crucible 5-0"))
			goTo(player, 300300000, 1265, 821, 359);
		else if (destination.equalsIgnoreCase("Crucible 5-1"))
			goTo(player, 300300000, 1256, 797, 359);
		else if (destination.equalsIgnoreCase("Crucible 6-0"))
			goTo(player, 300300000, 1596, 150, 129);
		else if (destination.equalsIgnoreCase("Crucible 6-1"))
			goTo(player, 300300000, 1628, 155, 126);
		else if (destination.equalsIgnoreCase("Crucible 7-0"))
			goTo(player, 300300000, 1813, 797, 470);
		else if (destination.equalsIgnoreCase("Crucible 7-1"))
			goTo(player, 300300000, 1785, 797, 470);
		else if (destination.equalsIgnoreCase("Crucible 8-0"))
			goTo(player, 300300000, 1776, 1728, 304);
		else if (destination.equalsIgnoreCase("Crucible 8-1"))
			goTo(player, 300300000, 1776, 1760, 304);
		else if (destination.equalsIgnoreCase("Crucible 9-0"))
			goTo(player, 300300000, 1357, 1748, 320);
		else if (destination.equalsIgnoreCase("Crucible 9-1"))
			goTo(player, 300300000, 1334, 1741, 316);
		else if (destination.equalsIgnoreCase("Crucible 10-0"))
			goTo(player, 300300000, 1750, 1255, 395);
		else if (destination.equalsIgnoreCase("Crucible 10-1"))
			goTo(player, 300300000, 1761, 1280, 395);
		// Arena Of Chaos
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 1"))
			goTo(player, 300350000, 1332, 1078, 340);
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 2"))
			goTo(player, 300350000, 599, 1854, 227);
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 3"))  
			goTo(player, 300350000, 663, 265, 512);
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 4"))
			goTo(player, 300350000, 1840, 1730, 302);
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 5"))
			goTo(player, 300350000, 1932, 1228, 270);
		else if (destination.equalsIgnoreCase("Arena Of Chaos - 6"))
			goTo(player, 300350000, 1949, 946, 224);

		/**
		 * Miscellaneous
		 */
		// Prison
		else if (destination.equalsIgnoreCase("Prison LF") || destination.equalsIgnoreCase("Тюрьма Элийцев"))
			goTo(player, 510010000, 256, 256, 49);
		else if (destination.equalsIgnoreCase("Prison DF") || destination.equalsIgnoreCase("Тюрма Асмодиан"))
			goTo(player, 520010000, 256, 256, 49);
		// Test
		else if (destination.equalsIgnoreCase("Test Dungeon"))
			goTo(player, 300020000, 104, 66, 25);
		else if (destination.equalsIgnoreCase("Test Basic"))
			goTo(player, 900020000, 144, 136, 20);
		else if (destination.equalsIgnoreCase("Test Server"))
			goTo(player, 900030000, 228, 171, 49);
		else if (destination.equalsIgnoreCase("Test GiantMonster"))
			goTo(player, 900100000, 196, 187, 20);
		// Unknown
		else if (destination.equalsIgnoreCase("IDAbPro"))
			goTo(player, 300010000, 270, 200, 206);
		// GM zone
		else if (destination.equalsIgnoreCase("gm"))
			goTo(player, 302320000, 396, 256, 230);
		else if (destination.equalsIgnoreCase("Tiamaranta") ||  destination.equalsIgnoreCase("Тиамаранта")) 
			goTo(player, 600030000, 281, 1736, 296);		
		else if (destination.equalsIgnoreCase("event") ||  destination.equalsIgnoreCase("ивент")) 
			goTo(player, 600030000, 1160, 1592, 353);		
		/**
		 * 2.5 Maps
		 */
		else if (destination.equalsIgnoreCase("Kaisinel Academy") ||  destination.equalsIgnoreCase("Священная арена Кайсинель")) 
			goTo(player, 110070000, 459, 251, 128);
		else if (destination.equalsIgnoreCase("Marchutan Priory") ||  destination.equalsIgnoreCase("Священная арена Маркутана")) 
			goTo(player, 120080000, 577, 250, 94);
		else if (destination.equalsIgnoreCase("Esoterrace") ||  destination.equalsIgnoreCase("Арака")) 
			goTo(player, 300250000, 333, 437, 326);
			
		/**
		 * 3.0 Maps
		 */
		else if (destination.equalsIgnoreCase("Pernon") ||  destination.equalsIgnoreCase("Фернон")) 
			goTo(player, 710010000, 1069, 1539, 98);
		else if (destination.equalsIgnoreCase("Oriel") ||  destination.equalsIgnoreCase("Элиан")) 
			goTo(player, 700010000, 1261, 1845, 98);
		else if (destination.equalsIgnoreCase("Steel Rake Cabin") || destination.equalsIgnoreCase("Плавник соло"))
			goTo(player, 300460000, 235.98f, 506.312f, 948.67346f);
		else if (destination.equalsIgnoreCase("Aturam") || destination.equalsIgnoreCase("Воздушная крепость Атурам"))
			goTo(player, 300240000, 636, 446, 655);
		else if (destination.equalsIgnoreCase("Elementis") || destination.equalsIgnoreCase("Лес Ратис"))
			goTo(player, 300260000, 176, 612, 231);
		else if (destination.equalsIgnoreCase("Argent") || destination.equalsIgnoreCase("Резиденция Доркель"))
			goTo(player, 300270000, 1005, 1089, 70);
		else if (destination.equalsIgnoreCase("Rentus") || destination.equalsIgnoreCase("База Рентас"))
			goTo(player, 300280000, 557, 593, 154);
		else if (destination.equalsIgnoreCase("Raksang"))
			goTo(player, 300310000, 665, 735, 1188);
		else if (destination.equalsIgnoreCase("Muada") || destination.equalsIgnoreCase("Гнездо владыки Песка"))
			goTo(player, 300380000, 492, 553, 106);
		else if (destination.equalsIgnoreCase("Satra") ||  destination.equalsIgnoreCase("Ситра")) 
			goTo(player, 300470000, 510, 180, 159);
		
		/**
		 * 3.5
		 */
		else if(destination.equalsIgnoreCase("Dragon Lords Refuge") ||  destination.equalsIgnoreCase("Пристанище Тиамат")) 
			goTo(player, 300520000, 506, 516, 242);
		
		else if(destination.equalsIgnoreCase("Throne of Blood") || destination.equalsIgnoreCase("Кровавый Трон"))
			goTo(player, 300520000, 495, 528, 417);
		

		/**
                * 4.7 Instances
                */	
		else if (destination.equalsIgnoreCase("idgel_dome") ||  destination.equalsIgnoreCase("Рунаториум")) 
			goTo(player, 301310000, 254, 179, 83);
		else if (destination.equalsIgnoreCase("linkgate_foundry") ||  destination.equalsIgnoreCase("Лаборатория Варуны")) 
			goTo(player, 301270000, 362, 260, 312);	
				
		/**
                */
                // New map 4.7
		else if (destination.equalsIgnoreCase("kaldor") ||  destination.equalsIgnoreCase("Кальдор")) 
			goTo(player, 600090000, 397, 1380, 163);
		else if (destination.equalsIgnoreCase("levinshor") ||  destination.equalsIgnoreCase("Герха")) 
			goTo(player, 600100000, 207, 183, 374);
		else if (destination.equalsIgnoreCase("belus") ||  destination.equalsIgnoreCase("Земли Белоса")) 
			goTo(player, 400020000, 1238, 1232, 1518);
		else if (destination.equalsIgnoreCase("transidium") ||  destination.equalsIgnoreCase("Святилище Атраксы")) 
			goTo(player, 400030000, 509, 513, 675);
		else if (destination.equalsIgnoreCase("aspida") ||  destination.equalsIgnoreCase("Земли Асфиты")) 
			goTo(player, 400040000, 1238, 1232, 1518);
		else if (destination.equalsIgnoreCase("atanatos") ||  destination.equalsIgnoreCase("Земли Атанатоса")) 
			goTo(player, 400050000, 1238, 1232, 1518);
		else if (destination.equalsIgnoreCase("disillon") ||  destination.equalsIgnoreCase("Земли Дисилона")) 
			goTo(player, 400060000, 1238, 1232, 1518);	
		
                // New instances 4.8
		else if (destination.equalsIgnoreCase("occupied rentus base") || destination.equalsIgnoreCase("Тайная база Рентаса"))
			goTo(player, 300620000, 557, 593, 154);
                
		// New maps 4.8
		else if (destination.equalsIgnoreCase("cygnea") ||  destination.equalsIgnoreCase("Сигния")) 
			goTo(player, 210070000, 2905, 803, 570);
		else if (destination.equalsIgnoreCase("enshar") ||  destination.equalsIgnoreCase("Эншар")) 
			goTo(player, 220080000, 454, 2262, 220);
		else if (destination.equalsIgnoreCase("griffoen") ||  destination.equalsIgnoreCase("Эльгеб")) 
			goTo(player, 210080000, 226, 111, 500);
		else if (destination.equalsIgnoreCase("new idian asmo") ||  destination.equalsIgnoreCase("Подземный каталам 1")) 
			goTo(player, 220100000, 684, 654, 515);
		else if (destination.equalsIgnoreCase("new idian elyos") ||  destination.equalsIgnoreCase("Подземный каталам 2")) 
			goTo(player, 210090000, 684, 654, 515);
		// Custom maps
		else if (destination.equalsIgnoreCase("Hexway") ||  destination.equalsIgnoreCase("Тоннель Предательства")) 
			goTo(player, 300700000, 430, 521, 357);
		
		else
			PacketSendUtility.sendMessage(player, "Could not find the specified destination !");
	}
	
	private static void goTo(final Player player, int worldId, float x, float y, float z) {
		WorldMap destinationMap = World.getInstance().getWorldMap(worldId);
		if (destinationMap.isInstanceType())
			TeleportService2.teleportTo(player, worldId, getInstanceId(worldId, player), x, y, z);
		else
			TeleportService2.teleportTo(player, worldId, x, y, z);
	}
	
	private static int getInstanceId(int worldId, Player player) {
		if (player.getWorldId() == worldId)	{
			WorldMapInstance registeredInstance = InstanceService.getRegisteredInstance(worldId, player.getObjectId());
			if (registeredInstance != null)
				return registeredInstance.getInstanceId();
		}
		WorldMapInstance newInstance = InstanceService.getNextAvailableInstance(worldId);
		InstanceService.registerPlayerWithInstance(newInstance, player);
		return newInstance.getInstanceId();
	}

}
