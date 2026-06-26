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
package org.lightning.digital.game.model;

/**
 * @author WeRn
 *
 */
public enum GmCommands {

    GM_MAIL_LIST,
    INVENTORY,
    SKILL,
    TELEPORTTO,
    STATUS,
    SEARCH,
    QUEST,
    GM_GUILDHISTORY,
    GM_BUDDY_LIST,
    RECALL,
    GM_COMMENT_LSIT,
    GM_COMMENT_ADD,
    CHECK_BOT1,
    CHECK_BOT99,
    BOOKMARK_ADD,
    GUILD;

    public static GmCommands getValue(String command) {
        for (GmCommands value : values()) {
            if (value.name().equals(command.toUpperCase())) {
                return value;
            }
        }
        throw new IllegalArgumentException("Invalid GmCommands id: " + command);
    }
}
