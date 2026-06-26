package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.actions.CompositionAction;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * Created with IntelliJ IDEA.
 * User: pixfid
 * Date: 7/14/13
 * Time: 5:30 PM
 */
public class CM_COMPOSITE_STONES extends AionClientPacket {

    private int compinationToolItemObjectId;
    private int firstItemObjectId;
    private int secondItemObjectId;


    /**
     * Constructs new client packet instance. ByBuffer and ClientConnection should be later set manually, after using this
     * constructor.
     *
     * @param opcode     packet id
     * @param state      connection valid state
     * @param restStates rest of connection valid state (optional - if there are more than one)
     */
    public CM_COMPOSITE_STONES(int opcode, AionConnection.State state, AionConnection.State... restStates) {
        super(opcode, state, restStates);
    }

    @Override
    protected void readImpl() {
        compinationToolItemObjectId = readD();
        firstItemObjectId = readD();
        secondItemObjectId = readD();
    }

    @Override
    protected void runImpl() {
        Player player = getConnection().getActivePlayer();
        if (player == null)
            return;

        if (player.isProtectionActive()) {
            player.getController().stopProtectionActiveTask();
        }

        if (player.isCasting()) {
            player.getController().cancelCurrentSkill();
        }

        Item tools = player.getInventory().getItemByObjId(compinationToolItemObjectId);
        if (tools == null)
            return;
        Item first = player.getInventory().getItemByObjId(firstItemObjectId);
        if (first == null)
            return;
        Item second = player.getInventory().getItemByObjId(secondItemObjectId);
        if (second == null)
            return;

        if (!RestrictionsManager.canUseItem(player, tools))
            return;

        CompositionAction action = new CompositionAction();

    		if(player.getPlayerAccount().isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_COMPOSITE_STONES) {
    			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
    			PacketSendUtility.sendMessage(player, "Account hacking attempt detected. You can't use this function. Please, contact your server support.");
    			return;
    		}
    		
        if (!action.canAct(player, tools, first, second))
            return;
    		
        action.act(player, tools, first, second);
    }
}
