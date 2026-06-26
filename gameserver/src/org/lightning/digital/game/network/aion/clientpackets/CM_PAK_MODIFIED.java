package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
//Пакет проверки файлов клиента, отправляется при первом запуске клиента и входе в игру.
public class CM_PAK_MODIFIED extends AionClientPacket {

	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(CM_PAK_MODIFIED.class);
	@SuppressWarnings("unused")
	private int unk;
	@SuppressWarnings("unused")
	private String packInfo;

	public CM_PAK_MODIFIED(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	/*
	 * 4.9 readC(): 2 - [PAK][MODIFIED,4915.715.1109.9818,F]
	 * data\animationmarkers\animationmarkers.pak 11361675 11355887 [1:OK] readC():
	 * 2 - [PAK][MODIFIED,4915.715.1109.9818,F] data\animations\animations.pak 23936
	 * 23932 [1:OK] readC(): 2 - [PAK][MODIFIED,4915.715.1109.9818,F] data\bm\bm.pak
	 * 3685 3654 [1:OK] readC(): 2 - [PAK][MODIFIED,4915.715.1109.9818,F]
	 * data\china\bm\bm.pak 2316 2312 [1:OK] readC(): 2 -
	 * [PAK][MODIFIED,4915.715.1109.9818,F] data\china\items\items.pak 12261 12256
	 * [1:OK] readC(): 2 - [AnimLen] File not found (Anim ID: 6) 4.9.1 - unk: 2
	 * pakInfo: [PAK][MODIFIED,4915.925.1207.9925,F]
	 * data\dialogs\80000-84999\80000-84999.pak 4350054 4296087 [1:OK] - unk: 2
	 * pakInfo: [PAK][MODIFIED,4915.925.1207.9925,F]
	 * data\dialogs\event_branch\event_branch.pak 1309304 1300011 [1:OK] - unk: 2
	 * pakInfo: [PAK][MODIFIED,4915.925.1207.9925,F] data\europe\bm\bm.pak 4157 4076
	 * [1:OK] - unk: 2 pakInfo: [PAK][MODIFIED,4915.925.1207.9925,F]
	 * data\items\items.pak 61379699 61336738 [1:OK] - unk: 2 pakInfo:
	 * [PAK][MODIFIED,4915.925.1207.9925,F] data\japan\world\world.pak 26642 26677
	 * [1:OK]
	 */
	@Override
	protected void readImpl() {
		unk = readC();
		packInfo = readS();
	}

	@Override
	protected void runImpl() {
//		if (packInfo.startsWith("[AnimLen]")) {
//			return;
//		}
//		if (packInfo != null) {
//			log.info(packInfo);
//			// S_REP_WEB_SESSIONKEY: result(1), key(7a9b0100470061006d0065004d006100)
//			return;
//		}
//		String info = packInfo.split(" ")[2];
//		int reading = Integer.parseInt(packInfo.split(" ")[3]);
//		int normalFile = 0;
//		switch (info) {
//		// 4.9
//		case "data\\animationmarkers\\animationmarkers.pak":
//			normalFile = 11361675;
//			break;
//		case "data\\animations\\animations.pak":
//			normalFile = 23936;
//			break;
//		case "data\\bm\\bm.pak":
//			normalFile = 3685;
//			break;
//		case "data\\china\\bm\\bm.pak":
//			normalFile = 2316;
//			break;
//		case "data\\china\\items\\items.pak":
//			normalFile = 12261;
//			break;
//		// 4.9.1
//		case "data\\dialogs\\80000-84999\\80000-84999.pak":
//			normalFile = 4350054;
//			break;
//		case "data\\dialogs\\event_branch\\event_branch.pak":
//			normalFile = 1309304;
//			break;
//		case "data\\europe\\bm\\bm.pak":
//			normalFile = 4157;
//			break;
//		case "data\\items\\items.pak":
//			normalFile = 61379699;
//			break;
//		case "data\\japan\\world\\world.pak":
//			normalFile = 26642;
//			break;
//		}
//		log.info("unk: " + unk + " pakInfo: " + packInfo);
//		if (normalFile != 0 && reading != normalFile) {
//			Player p = getConnection().getActivePlayer();
//			log.warn("NO VALID FILE " + info + " reading: " + reading + " playerName: " + p.getName() + " AcountName: "
//					+ p.getAcountName());
//		}
	}

}
