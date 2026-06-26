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
package org.lightning.digital.game.model.templates.item.actions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerAppearanceDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerAppearance;
import org.lightning.digital.game.model.templates.cosmeticitems.CosmeticItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CosmeticItemAction")
public class CosmeticItemAction extends AbstractItemAction {

	@XmlAttribute(name = "name")
	protected String cosmeticName;

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		CosmeticItemTemplate template = DataManager.COSMETIC_ITEMS_DATA.getCosmeticItemsTemplate(cosmeticName);
		if (template == null) {
			return false;
		}
		if (!template.getRace().equals(player.getRace()) && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
			return false;
		}
		if (!template.getGenderPermitted().equals("ALL")) {
			if (!player.getGender().toString().equals(template.getGenderPermitted())) {
				return false;
			}
		}
		if(player.getMoveController().isInMove())
			return false;
		if(PlayerActions.isInPlayerMode(player, PlayerMode.RIDE))
			return false;
		return true;
	}

	@Override
	public void act(final Player player, Item parentItem, Item targetItem) {
		CosmeticItemTemplate template = DataManager.COSMETIC_ITEMS_DATA.getCosmeticItemsTemplate(cosmeticName);
		PlayerAppearance playerAppearance = player.getPlayerAppearance();
		String type = template.getType();
		int id = template.getId();
		if (type.equals("hair_color")) {
			playerAppearance.setHairRGB(id);
		}
		else if (type.equals("face_color")) {
			playerAppearance.setSkinRGB(id);
		}
		else if (type.equals("lip_color")) {
			playerAppearance.setLipRGB(id);
		}
		else if (type.equals("eye_color")) {
			playerAppearance.setEyeRGB(id);
		}
		else if (type.equals("hair_type")) {
			playerAppearance.setHair(id);
		}
		else if (type.equals("face_type")) {
			playerAppearance.setFace(id);
		}
		else if (type.equals("voice_type")) {
			playerAppearance.setVoice(id);
		}
		else if (type.equals("makeup_type")) {
			playerAppearance.setTattoo(id);
		}
		else if (type.equals("tattoo_type")) {
			playerAppearance.setDeco(id);
		}
		else if (type.equals("preset_name")) {
			CosmeticItemTemplate.Preset preset = template.getPreset();
			playerAppearance.setEyeRGB((preset.getEyeColor()));
			playerAppearance.setLipRGB((preset.getLipColor()));
			playerAppearance.setHairRGB((preset.getHairColor()));
			playerAppearance.setSkinRGB((preset.getEyeColor()));
			playerAppearance.setHair((preset.getHairType()));
			playerAppearance.setFace((preset.getFaceType()));
			playerAppearance.setHeight((preset.getScale()));
		}
		MySQLDataBaseLoader.get(PlayerAppearanceDAO.class).store(player);
		player.getInventory().delete(targetItem);
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		player.clearKnownlist();
		player.updateKnownlist();
	}
}
