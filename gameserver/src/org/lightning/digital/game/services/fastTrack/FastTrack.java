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
package org.lightning.digital.game.services.fastTrack;

/**
 * @author WeRn
 *
 */
public class FastTrack {

    private int serverId;
    private int iconSet;
    private int minlevel, maxlevel;

    public FastTrack(int serverId, boolean sendIcon, int minLevel, int maxLevel) {
        this.serverId = serverId;
        this.iconSet = sendIcon ? 257 : 513;
        this.minlevel = minLevel;
        this.maxlevel = maxLevel;
    }

    public int getServerId() {
        return serverId;
    }

    public int getIconSet() {
        return iconSet;
    }

    public int getMinLevel() {
        return minlevel;
    }

    public int getMaxLevel() {
        return maxlevel;
    }
}
