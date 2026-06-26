/*
 * This file is part of Lightning Digital <lightning-digital.org>.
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
package org.lightning.digital.game.model.gameobjects.player;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Player macrosses collection, contains all player macrosses.
 *
 * @author WeRn
 */
public class MacroList {

    private static final Logger logger = LoggerFactory.getLogger(MacroList.class);
    private final Map<Integer, String> macrosses;

    public MacroList() {
        this.macrosses = new HashMap<Integer, String>(12);
    }

    public MacroList(Map<Integer, String> arg) {
        this.macrosses = arg;
    }

    public Map<Integer, String> getMacrosses() {
        return Collections.unmodifiableMap(macrosses);
    }

    public synchronized boolean addMacro(int macroPosition, String macroXML) {
        if (macrosses.containsKey(macroPosition)) {
            macrosses.remove(macroPosition);
            macrosses.put(macroPosition, macroXML);
            return false;
        }

        macrosses.put(macroPosition, macroXML);
        return true;
    }

    public synchronized boolean removeMacro(int macroPosition) {
        String m = macrosses.remove(macroPosition);
        if (m == null)//
        {
            logger.warn("Trying to remove non existing macro.");
            return false;
        }
        return true;
    }


    public int getSize() {
        return macrosses.size();
    }

    /**
     * Returns an unmodifiable map of macro id to macro contents.
     * NOTE: Retail sends only 12 macros per packet, that's why we have to split macros
     */
    public Map<Integer, String> getMarcosPart() {
        Map<Integer, String> macrosPart = new HashMap<Integer, String>();
        for (int i = 0; i <= 12; i++) {
            macrosPart.put(i, macrosses.get(i));
        }
        return Collections.unmodifiableMap(macrosPart);
    }
}
