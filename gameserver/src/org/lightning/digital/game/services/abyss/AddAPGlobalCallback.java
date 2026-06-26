/* Decompiler 9ms, total 184ms, lines 33 */
package org.lightning.digital.game.services.abyss;

import com.aionemu.commons.callbacks.Callback;
import com.aionemu.commons.callbacks.CallbackResult;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;

public abstract class AddAPGlobalCallback implements Callback {
   public CallbackResult beforeCall(Object obj, Object[] args) {
      return CallbackResult.newContinue();
   }

   public CallbackResult afterCall(Object obj, Object[] args, Object methodResult) {
      Player player = (Player)args[0];
      VisibleObject creature = (VisibleObject)args[1];
      int abyssPoints = (Integer)args[2];
      if (creature instanceof Player) {
         this.onAbyssPointsAdded(player, abyssPoints);
      } else if (creature instanceof SiegeNpc && !((SiegeNpc)creature).getSpawn().isPeace()) {
         this.onAbyssPointsAdded(player, abyssPoints);
      }

      return CallbackResult.newContinue();
   }

   public Class<? extends Callback> getBaseClass() {
      return AddAPGlobalCallback.class;
   }

   public abstract void onAbyssPointsAdded(Player var1, int var2);
}