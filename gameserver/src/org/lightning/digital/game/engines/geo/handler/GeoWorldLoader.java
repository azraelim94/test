/*
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, 
 * MA  02110-1301, USA.
 *
 * http://www.gnu.org/copyleft/gpl.html
 */
package org.lightning.digital.game.engines.geo.handler;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.MappedByteBuffer;
import java.nio.ShortBuffer;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.zone.ZoneEngine;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.templates.materials.MaterialTemplate;
import org.lightning.digital.game.model.templates.staticdoor.StaticDoorTemplate;
import org.lightning.digital.game.model.templates.staticdoor.StaticDoorWorld;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.geo.bounding.BoundingBox;
import com.aionemu.commons.geo.bounding.BoundingVolume;
import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.math.Matrix3f;
import com.aionemu.commons.geo.math.Vector3f;
import com.aionemu.commons.geo.scene.Box;
import com.aionemu.commons.geo.scene.Geometry;
import com.aionemu.commons.geo.scene.Mesh;
import com.aionemu.commons.geo.scene.Node;
import com.aionemu.commons.geo.scene.Spatial;
import com.aionemu.commons.geo.scene.VertexBuffer;
import com.aionemu.commons.geo.scene.mesh.DoorGeometry;

import sun.misc.Cleaner;
import sun.nio.ch.DirectBuffer;

/**
 * @author Mr. Poke
 */
public class GeoWorldLoader {

	private static final Logger log = LoggerFactory.getLogger(GeoWorldLoader.class);

	private static String GEO_DIR = "data/geo/";

	private static boolean DEBUG = false;

	public static void setDebugMod(boolean debug) {
		DEBUG = debug;
	}

	public static Map<String, Spatial> loadMeshs(String fileName) throws IOException {
		Map<String, Spatial> geoms = new HashMap<String, Spatial>();
		File geoFile = new File(fileName);
		FileChannel roChannel = null;
		MappedByteBuffer geo = null;
		try (RandomAccessFile file = new RandomAccessFile(geoFile, "r")) {
			roChannel = file.getChannel();
			int size = (int) roChannel.size();
			geo = roChannel.map(FileChannel.MapMode.READ_ONLY, 0, size).load();
			geo.order(ByteOrder.LITTLE_ENDIAN);
			while (geo.hasRemaining()) {
				short namelenght = geo.getShort();
				byte[] nameByte = new byte[namelenght];
				geo.get(nameByte);
				String name = new String(nameByte).intern();
				Node node = new Node(DEBUG ? name : null);
				byte intentions = 0;
				byte singleChildMaterialId = -1;
				int modelCount = geo.getShort();
				for (int c = 0; c < modelCount; c++) {
					Mesh m = new Mesh();

					int vectorCount = (geo.getInt()) * 3; //Update new GEO parser
					ByteBuffer floatBuffer = MappedByteBuffer.allocateDirect(vectorCount * 4);
					FloatBuffer vertices = floatBuffer.asFloatBuffer();
					for (int x = 0; x < vectorCount; x++) {
						vertices.put(geo.getFloat());
					}

					int triangles = geo.getInt();
					ByteBuffer shortBuffer = MappedByteBuffer.allocateDirect(triangles * 2);
					ShortBuffer indexes = shortBuffer.asShortBuffer();
					for (int x = 0; x < triangles; x++) {
						indexes.put(geo.getShort());
					}

					Geometry geom = null;
					m.setCollisionFlags(geo.getShort());
					if ((m.getIntentions() & CollisionIntention.MOVEABLE.getId()) != 0) {
						// TODO: skip moveable collisions (ships, shugo boxes), not handled yet
						continue;
					}
					intentions |= m.getIntentions();
					m.setBuffer(VertexBuffer.Type.Position, 3, vertices);
					m.setBuffer(VertexBuffer.Type.Index, 3, indexes);
					m.createCollisionData();

					if ((intentions & CollisionIntention.DOOR.getId()) != 0 && (intentions & CollisionIntention.PHYSICAL.getId()) != 0) {
						if (!GeoDataConfig.GEO_DOORS_ENABLE)
							continue;
						// Ignore mesh for now, should set sizes to 0 in geodata parser
						geom = new DoorGeometry(name);
					}
					else {
						MaterialTemplate mtl = DataManager.MATERIAL_DATA.getTemplate(m.getMaterialId());
						geom = new Geometry(null, m);
						if (mtl != null || m.getMaterialId() == 11) {
							node.setName(name);
						}
						if (modelCount == 1) {
							geom.setName(name);
							singleChildMaterialId = geom.getMaterialId();
						}
						else
							geom.setName(("child" + c + "_" + name).intern());
						node.attachChild(geom);
					}
					geoms.put(geom.getName(), geom);
				}
				node.setCollisionFlags((short) (intentions << 8 | singleChildMaterialId & 0xFF));
				if (!node.getChildren().isEmpty()) {
					geoms.put(name, node);
				}
			}
			destroyDirectByteBuffer(geo);
		}
		return geoms;

	}

	public static boolean loadWorld(int worldId, Map<String, Spatial> models, GeoMap map) throws IOException {
		File geoFile = new File(GEO_DIR + worldId + ".geo");
		FileChannel roChannel = null;
		MappedByteBuffer geo = null;

		try (RandomAccessFile file = new RandomAccessFile(geoFile, "r")) {
			roChannel = file.getChannel();
			geo = roChannel.map(FileChannel.MapMode.READ_ONLY, 0, (int) roChannel.size()).load();
			geo.order(ByteOrder.LITTLE_ENDIAN);
			 if (geo.get() == 0) { //Update new GEO parser
		            // no terrain
		            map.setTerrainData(new short[]{geo.getShort()});
		            /*int cutoutSize =*/ geo.getInt();
		        } else {
		            int size = geo.getInt();
		            short[] terrainData = new short[size];
		            for (int i = 0; i < size; i++) {
		                terrainData[i] = geo.getShort();
		            }
		            map.setTerrainData(terrainData);

		            // read list of terrain indexes to remove.
		            int cutoutSize = geo.getInt();
		            if (cutoutSize > 0) {
		                int[] cutoutData = new int[cutoutSize];
		                for (int i = 0; i < cutoutSize; i++) {
		                    cutoutData[i] = geo.getInt();
		                }
		                map.setTerrainCutouts(cutoutData); 
		            }
		        }

			while (geo.hasRemaining()) {
				int nameLength = geo.getShort();
				byte[] nameByte = new byte[nameLength];
				geo.get(nameByte);
				String name = new String(nameByte);
				Vector3f loc = new Vector3f(geo.getFloat(), geo.getFloat(), geo.getFloat());
				float[] matrix = new float[9];
				for (int i = 0; i < 9; i++)
					matrix[i] = geo.getFloat();
				float scale = geo.getFloat();
				geo.get(); // TODO : use the data: EventType eventType = EventType.fromByte(geo.get());
				Matrix3f matrix3f = new Matrix3f();
				matrix3f.set(matrix);
				Spatial node = models.get(name.toLowerCase().intern());
				try {
					if (node != null) {
						Spatial nodeClone = node;
						if (node instanceof DoorGeometry) {
							try {
								nodeClone = node.clone();
							}
							catch (CloneNotSupportedException e) {
								e.printStackTrace();
							}
							if (createDoors(nodeClone, worldId, matrix3f, loc, scale)) {
								map.attachChild(nodeClone);
							}
						}
						else {
							nodeClone = attachChild(map, node, matrix3f, loc, scale);
							List<Spatial> children = ((Node) node).descendantMatches("child\\d+_" + name.replace("\\", "\\\\"));
							if (children.size() == 0) {
								createZone(nodeClone, worldId, 0);
							}
							else {
								for (int c = 0; c < children.size(); c++) {
									Spatial child = children.get(c);
									nodeClone = attachChild(map, child, matrix3f, loc, scale);
									createZone(nodeClone, worldId, c + 1);
								}
							}
						}
					}
				}
				catch (Throwable t) {
					log.error(t.toString());
				}
			}
			destroyDirectByteBuffer(geo);
			map.updateModelBound();
		}
		return true;
	}

	private static Spatial attachChild(GeoMap map, Spatial node, Matrix3f matrix, Vector3f location, float scale) {
		Spatial nodeClone = node;
		try {
			nodeClone = node.clone();
		}
		catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
		nodeClone.setTransform(matrix, location, scale);
		nodeClone.updateModelBound();
		map.attachChild(nodeClone);
		return nodeClone;
	}

	private static void createZone(Spatial node, int worldId, int childNumber) {
		if (GeoDataConfig.GEO_MATERIALS_ENABLE && (node.getIntentions() & CollisionIntention.MATERIAL.getId()) != 0) {
			BoundingVolume bv = node.getWorldBound();
			int regionId = getVectorHash(bv.getCenter().x, bv.getCenter().y, bv.getCenter().z);
			int index = node.getName().lastIndexOf('\\');
			int dotIndex = node.getName().lastIndexOf('.');
			String zoneName = node.getName().substring(index + 1, dotIndex).toUpperCase();
			if (childNumber > 0)
				zoneName += "_CHILD" + childNumber;
			String existingName = zoneName + "_" + regionId + "_" + worldId;
			if (ZoneName.getId(existingName) != ZoneName.getId(ZoneName.NONE)) {
				// for override
				zoneName += "_" + regionId;
				node.setName(zoneName);
				ZoneEngine.getInstance().createMaterialZoneTemplate(node, worldId, node.getMaterialId(), true);
			}
			else {
				node.setName(zoneName);
				ZoneEngine.getInstance().createMaterialZoneTemplate(node, regionId, worldId, node.getMaterialId());
			}
		}
	}

	/*
	 * This method creates boxes for doors. Any geo meshes are ignored, however, the bounds are rechecked 
	 * for boxes during the creation. Boxes are more efficient way to handle collisions. So, it replaces 
	 * geo mesh with the artfitial Box geometry, taken from the static_doors.xml. Basically, you can create
	 * missing doors here but that is not implemented. matrix is never used, as well as scale.
	 * Those two arguments are needed if location MUST be repositioned according to geo mesh.
	 * Geo may have both meshes from mission xml and from other files, so you never know. But now we handle
	 * just mission xml. Other meshes are ignored.
	 */
	private static boolean createDoors(Spatial node, int worldId, Matrix3f matrix, Vector3f location, float scale) {
		DoorGeometry geom = (DoorGeometry) node;

		StaticDoorWorld worldDoors = DataManager.STATICDOOR_DATA.getStaticDoorWorlds(worldId);

		for (StaticDoorTemplate template : worldDoors.getStaticDoors()) {
			BoundingBox boundingBox = template.getBoundingBox();
			if (boundingBox == null)
				continue; // absent in static doors templates, don't add it (why? but templates must be updated as well)

			// Check if location is inside the template box. Usually, it's a center of box
			if (!boundingBox.contains(location)) {
				Vector3f templatePos = null;
				// Not inside? Crappy templates, check the position then and do the best
				if (template.getX() != null) {
					// enough to check one coordinate for presence
					templatePos = new Vector3f(template.getX(), template.getY(), template.getZ());
					if (location.distance(templatePos) > 1f)
						continue;
				}
				else
					continue;
			}

			// Replace geo mesh
			Box boxMesh = new Box(boundingBox.getMin(new Vector3f()), boundingBox.getMax(new Vector3f()));
			geom.setMesh(boxMesh);
			// Assign flags if they are missing in geo (geo bugs)
			geom.setCollisionFlags((short)((CollisionIntention.DOOR.getId() | CollisionIntention.PHYSICAL.getId()) << 8));
			break;
		}
		if (geom.getMesh() == null) {
			log.warn("No template for geo door " + node.getName() + " (map=" + worldId + "; pos=" + location.toString() + ")");
			return false;
		}

		// Here if geo has a real mesh, it expands as big as it should be, so replacement falls back to geo mesh
		node.updateModelBound();
		BoundingVolume bv = node.getWorldBound();
		int regionId = getVectorHash(bv.getCenter().x, bv.getCenter().y, bv.getCenter().z);
		int index = node.getName().lastIndexOf('\\');
		// Create a unique name for doors
		String doorName = worldId + "_" + "DOOR" + "_" + regionId + "_" + node.getName().substring(index + 1).toUpperCase();
		node.setName(doorName);
		return true;
	}

	/**
	 * Hash formula from paper <a href="http://www.beosil.com/download/CollisionDetectionHashing_VMV03.pdf">
	 * Optimized Spatial Hashing for Collision Detection of Deformable Objects</a><br> Hash table size 900000,
	 * the higher value, more precision
	 */
	private static int getVectorHash(float x, float y, float z) {
		long xIntBits = Float.floatToIntBits(x);
		long yIntBits = Float.floatToIntBits(y);
		long zIntBits = Float.floatToIntBits(z);
		return (int) ((xIntBits * 73856093 ^ yIntBits * 19349663 ^ zIntBits * 83492791) % 900000);
	}

	private static void destroyDirectByteBuffer(Buffer toBeDestroyed) {
		Cleaner cleaner = ((DirectBuffer) toBeDestroyed).cleaner();
		if (cleaner != null)
			cleaner.clean();
	}
}
