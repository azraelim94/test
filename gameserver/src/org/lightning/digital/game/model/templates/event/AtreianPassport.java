/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.model.templates.event;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.datatype.XMLGregorianCalendar;

import org.joda.time.DateTime;
import org.lightning.digital.game.model.AttendType;
import org.lightning.digital.game.utils.gametime.DateTimeUtil;


/**
 * @author Alcapwnd
 */
@XmlRootElement(name = "login_event")
@XmlAccessorType(XmlAccessType.NONE)
public class AtreianPassport {
    @XmlAttribute(name = "id", required = true)
    private int id;
    @XmlAttribute(name = "name")
    private String name = "";
    @XmlAttribute(name = "active", required = true)
    private int active;
    @XmlAttribute(name = "period_start", required = true)
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar pStart;
    @XmlAttribute(name = "period_end", required = true)
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar pEnd;
    @XmlAttribute(name = "attend_type", required = true)
    private AttendType attendType;
    @XmlAttribute(name = "attend_num")
    private int attendNum;
    @XmlAttribute(name = "reward_item", required = true)
    private int rewardItem;
    @XmlAttribute(name = "reward_item_num", required = true)
    private int rewardItemNum = 1;
    @XmlAttribute(name = "reward_item_expire")
    private int rewardItemExpire;
    @XmlTransient
    private int rewardId = 0;

    public int getId() {
        return id;
    }

    public int getActive() {
        return active;
    }

    public String getName() {
        return name;
    }

    public DateTime getPeriodStart() {
        return DateTimeUtil.getDateTime(pStart.toGregorianCalendar());
    }

    public DateTime getPeriodEnd() {
        return DateTimeUtil.getDateTime(pEnd.toGregorianCalendar());
    }

    public AttendType getAttendType() {
        return attendType;
    }

    public int getAttendNum() {
        return attendNum;
    }

    public int getRewardItem() {
        return rewardItem;
    }

    public int getRewardItemNum() {
        return rewardItemNum;
    }

    public int getRewardItemExpire() {
        return rewardItemExpire;
    }
}
