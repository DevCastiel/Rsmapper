/*
 * Decompiled with CFR 0.152.
 */
import com.alex.io.InputStream;
import com.alex.store.ArchiveReference;
import com.alex.store.FileReference;
import com.rs.cache.Cache;
import com.rs.cache.io.OutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Iterator;
import javax.swing.JOptionPane;

public class WorldmapEditor {
    int regionId;
    String details_archiveName;
    int details_archiveId;
    int details_fileId;
    int area_archiveId;
    int area_fileId;
    int regionXWorldCoordinate = 0;
    int regionYWorldCoordinate = 0;
    int totalXTiles = 0;
    int totalYTiles = 0;

    public void load(int regionId) {
        this.regionId = regionId;
        this.details_archiveId = Cache.getStore().getIndexes()[23].getArchiveId("details");
        byte[] data = WorldmapEditor.getFile(this.details_archiveId, 0);
        if (data != null) {
            int validFiles = Cache.getStore().getIndexes()[23].getValidFilesCount(this.details_archiveId);
            int i2 = 0;
            while (i2 < validFiles) {
                InputStream buffer = new InputStream(WorldmapEditor.getFile(this.details_archiveId, i2));
                String archivename = buffer.readString();
                buffer.readString();
                buffer.readInt();
                buffer.readInt();
                buffer.readUnsignedByte();
                buffer.readUnsignedByte();
                buffer.readUnsignedByte();
                int areas = buffer.readUnsignedByte();
                int area = 0;
                while (area < areas) {
                    int n2;
                    FileReference[] fileReferenceArray;
                    int fi;
                    int n3;
                    int ar;
                    int y;
                    int plane = buffer.readUnsignedByte();
                    int minX = buffer.readUnsignedShort();
                    int minY = buffer.readUnsignedShort();
                    int maxX = buffer.readUnsignedShort();
                    int maxY = buffer.readUnsignedShort();
                    boolean found = false;
                    int x = minX;
                    while (x < maxX) {
                        y = minY;
                        while (y < maxY) {
                            if (Utils.getRegionId(x, y) == regionId && plane == (Class295.myPlayer == null ? (byte)0 : Class295.myPlayer.plane)) {
                                this.details_fileId = i2;
                                ar = 0;
                                ArchiveReference[] archiveReferenceArray = Cache.getStore().getIndexes()[23].getTable().getArchives();
                                n3 = archiveReferenceArray.length;
                                int n4 = 0;
                                while (n4 < n3) {
                                    ArchiveReference a2 = archiveReferenceArray[n4];
                                    if (Cache.getStore().getIndexes()[23].archiveExists(ar) && a2.getNameHash() == archivename.hashCode()) {
                                        this.area_archiveId = ar;
                                    }
                                    ++ar;
                                    ++n4;
                                }
                                fi = 0;
                                fileReferenceArray = Cache.getStore().getIndexes()[23].getTable().getArchives()[this.area_archiveId].getFiles();
                                n2 = fileReferenceArray.length;
                                n3 = 0;
                                while (n3 < n2) {
                                    FileReference f = fileReferenceArray[n3];
                                    if (Cache.getStore().getIndexes()[23].fileExists(this.area_archiveId, fi) && f.getNameHash() == "area".hashCode()) {
                                        this.area_fileId = fi;
                                    }
                                    ++fi;
                                    ++n3;
                                }
                                found = true;
                                break;
                            }
                            ++y;
                        }
                        if (found) break;
                        ++x;
                    }
                    minX = buffer.readUnsignedShort();
                    minY = buffer.readUnsignedShort();
                    maxX = buffer.readUnsignedShort();
                    maxY = buffer.readUnsignedShort();
                    if (!found) {
                        x = minX;
                        while (x < maxX) {
                            y = minY;
                            while (y < maxY) {
                                if (Utils.getRegionId(x, y) == regionId && plane == (Class295.myPlayer == null ? (byte)0 : Class295.myPlayer.plane)) {
                                    this.details_fileId = i2;
                                    ar = 0;
                                    ArchiveReference[] archiveReferenceArray = Cache.getStore().getIndexes()[23].getTable().getArchives();
                                    n3 = archiveReferenceArray.length;
                                    int f = 0;
                                    while (f < n3) {
                                        ArchiveReference a3 = archiveReferenceArray[f];
                                        if (Cache.getStore().getIndexes()[23].archiveExists(ar) && a3.getNameHash() == archivename.hashCode()) {
                                            this.area_archiveId = ar;
                                            break;
                                        }
                                        ++ar;
                                        ++f;
                                    }
                                    fi = 0;
                                    fileReferenceArray = Cache.getStore().getIndexes()[23].getTable().getArchives()[this.area_archiveId].getFiles();
                                    n2 = fileReferenceArray.length;
                                    n3 = 0;
                                    while (n3 < n2) {
                                        FileReference f2 = fileReferenceArray[n3];
                                        if (Cache.getStore().getIndexes()[23].fileExists(this.area_archiveId, fi) && f2.getNameHash() == "area".hashCode()) {
                                            this.area_fileId = fi;
                                            break;
                                        }
                                        ++fi;
                                        ++n3;
                                    }
                                    found = true;
                                    break;
                                }
                                ++y;
                            }
                            if (found) break;
                            ++x;
                        }
                    }
                    ++area;
                }
                ++i2;
            }
            int minimumX = 12800;
            int minimumY = 12800;
            int maximumX = 0;
            int maximumY = 0;
            ArrayList bounds = (ArrayList)this.getDetailsAttribute("bounds");
            if (bounds != null) {
                Iterator it = bounds.iterator();
                while (it.hasNext()) {
                    it.next();
                    WorldTile[] b = (WorldTile[])it.next();
                    if (b[0].getY() < minimumY) {
                        minimumY = b[0].getY();
                    }
                    if (b[0].getX() < minimumX) {
                        minimumX = b[0].getX();
                    }
                    if (b[1].getX() > maximumX) {
                        maximumX = b[1].getX();
                    }
                    if (b[1].getY() <= maximumY) continue;
                    maximumY = b[1].getY();
                }
                this.regionXWorldCoordinate = minimumX >> 6 << 6;
                this.regionYWorldCoordinate = minimumY >> 6 << 6;
                this.totalXTiles = (maximumX >> 6 << 6) - (this.regionXWorldCoordinate - 64);
                this.totalYTiles = 64 + -this.regionYWorldCoordinate + (maximumY >> 6 << 6);
            }
        }
    }

    public static byte[] getFile(int archiveId, int fileId) {
        return Cache.getStore().getIndexes()[23].getFile(archiveId, fileId);
    }

    public Object getDetailsAttribute(String attribute) {
        byte[] data = WorldmapEditor.getFile(this.details_archiveId, this.details_fileId);
        ArrayList<WorldTile[]> bounds = new ArrayList<WorldTile[]>();
        if (data != null) {
            InputStream buffer = new InputStream(data);
            String archivename = buffer.readString();
            String displayName = buffer.readString();
            int center = buffer.readInt();
            int emptySpace = buffer.readInt();
            boolean accessibleLinks = buffer.readUnsignedByte() == 1;
            int zoom = buffer.readUnsignedByte();
            int unknown = buffer.readUnsignedByte();
            int planes = buffer.readUnsignedByte();
            int i2 = 0;
            while (i2 < planes) {
                int plane = buffer.readUnsignedByte();
                int minX = buffer.readUnsignedShort();
                int minY = buffer.readUnsignedShort();
                int maxX = buffer.readUnsignedShort();
                int maxY = buffer.readUnsignedShort();
                bounds.add(new WorldTile[]{new WorldTile(minX, minY, plane, false), new WorldTile(maxX, maxY, plane, false)});
                minX = buffer.readUnsignedShort();
                minY = buffer.readUnsignedShort();
                maxX = buffer.readUnsignedShort();
                maxY = buffer.readUnsignedShort();
                bounds.add(new WorldTile[]{new WorldTile(minX, minY, plane, false), new WorldTile(maxX, maxY, plane, false)});
                ++i2;
            }
            if (attribute.equalsIgnoreCase("archivename")) {
                return archivename;
            }
            if (attribute.equalsIgnoreCase("displayname")) {
                return displayName;
            }
            if (attribute.equalsIgnoreCase("center")) {
                return center;
            }
            if (attribute.equalsIgnoreCase("emptycolor")) {
                return emptySpace;
            }
            if (attribute.equalsIgnoreCase("accessible")) {
                return accessibleLinks ? 1 : 0;
            }
            if (attribute.equalsIgnoreCase("zoom")) {
                return zoom;
            }
            if (attribute.equalsIgnoreCase("unknown")) {
                return unknown;
            }
            if (attribute.equalsIgnoreCase("bounds")) {
                return bounds;
            }
        }
        return "null";
    }

    public byte[] getAreaFileData() {
        return Cache.getStore().getIndexes()[23].getFile(this.area_archiveId, this.area_fileId);
    }

    public void packToCache(String type) {
        block59: {
            if (type.equalsIgnoreCase("details") || !type.equalsIgnoreCase("area")) break block59;
            byte[] oldData = WorldmapEditor.getFile(this.area_archiveId, this.area_fileId);
            if (oldData == null) {
                JOptionPane.showMessageDialog(null, "No area file exists", "ERROR", 0);
                return;
            }
            InputStream is = new InputStream(oldData);
            OutputStream output = new OutputStream();
            int underlayPaletteSize = is.readUnsignedByte();
            output.writeByte(underlayPaletteSize);
            int[] underlayPalette = new int[underlayPaletteSize];
            int i_182_ = 0;
            while (i_182_ < underlayPaletteSize) {
                underlayPalette[i_182_] = is.readUnsignedByte();
                output.writeByte(underlayPalette[i_182_]);
                ++i_182_;
            }
            int overlayPaletteSize = is.readUnsignedByte();
            output.writeByte(overlayPaletteSize);
            int[] overlayPalette = new int[overlayPaletteSize];
            int i_185_ = 0;
            while (i_185_ < overlayPaletteSize) {
                overlayPalette[i_185_] = is.readUnsignedByte();
                output.writeByte(overlayPalette[i_185_]);
                ++i_185_;
            }
            while (is.getOffset() < is.getBuffer().length) {
                int condition = is.readUnsignedByte();
                output.writeByte(condition);
                int regionLocalX = is.readUnsignedByte();
                int regionLocalY = is.readUnsignedByte();
                output.writeByte(regionLocalX);
                output.writeByte(regionLocalY);
                int i_194_ = 0;
                int i_195_ = 0;
                if (condition != 0) {
                    i_194_ = is.readUnsignedByte();
                    i_195_ = is.readUnsignedByte();
                    output.writeByte(i_194_);
                    output.writeByte(i_195_);
                }
                int localX = 0;
                while (localX < (condition == 0 ? 64 : 8)) {
                    int localY = 0;
                    while (localY < (condition == 0 ? 64 : 8)) {
                        block58: {
                            int i_168_;
                            int i_167_;
                            int numObjects;
                            boolean hasObjects;
                            block60: {
                                int[] obj;
                                int tileOnY;
                                int tileOnX;
                                block62: {
                                    int mask;
                                    block61: {
                                        int xWorldCoordinate = condition == 0 ? regionLocalX * 64 + localX : regionLocalX * 64 + i_194_ * 8 + localX;
                                        int yWorldCoordinate = condition == 0 ? regionLocalY * 64 + localY : regionLocalY * 64 + i_195_ * 8 + localY;
                                        tileOnX = xWorldCoordinate - this.regionXWorldCoordinate;
                                        tileOnY = yWorldCoordinate - this.regionYWorldCoordinate;
                                        if (this.regionXWorldCoordinate + tileOnX < Utils.getRegionCoordX(this.regionId) || this.regionXWorldCoordinate + tileOnX >= Utils.getRegionCoordX(this.regionId) + 64 || this.regionYWorldCoordinate + tileOnY < Utils.getRegionCoordY(this.regionId) || this.regionYWorldCoordinate + tileOnY >= Utils.getRegionCoordY(this.regionId) + 64) break block60;
                                        mask = is.readUnsignedByte();
                                        if ((mask & 1) != 0) break block61;
                                        boolean setUnderlay = (mask & 2) == 0;
                                        int textureId = mask >> 2 & 0x3F;
                                        if (textureId == 62) break block62;
                                        if (textureId == 63) {
                                            is.readUnsignedByte();
                                        }
                                        if (setUnderlay) break block62;
                                        is.readByte();
                                        break block62;
                                    }
                                    int numIterations = (mask >> 1 & 3) + 1;
                                    boolean setOverlay = (mask & 8) != 0;
                                    hasObjects = (mask & 0x10) != 0;
                                    int iteration = 0;
                                    while (iteration < numIterations) {
                                        is.readUnsignedByte();
                                        if (setOverlay) {
                                            is.readUnsignedByte();
                                            is.readUnsignedByte();
                                        }
                                        numObjects = 0;
                                        if (hasObjects) {
                                            numObjects = is.readUnsignedByte();
                                        }
                                        if (iteration == 0) {
                                            if (numObjects == 1) {
                                                is.readUnsignedShort();
                                                is.readByte();
                                            } else if (numObjects > 1) {
                                                i_167_ = 0;
                                                while (i_167_ < numObjects) {
                                                    is.readUnsignedShort();
                                                    is.readByte();
                                                    ++i_167_;
                                                }
                                            }
                                        } else if (numObjects > 0) {
                                            i_168_ = 0;
                                            while (i_168_ < numObjects) {
                                                is.readUnsignedShort();
                                                is.readByte();
                                                ++i_168_;
                                            }
                                        }
                                        ++iteration;
                                    }
                                }
                                int lx = Utils.getLocalXFromCoordX(this.regionXWorldCoordinate + tileOnX, RSMapperClient.regionId);
                                int ly = Utils.getLocalYFromCoordY(this.regionYWorldCoordinate + tileOnY, RSMapperClient.regionId);
                                int plane = 0;
                                if ((RSMapperClient.editor.mapEditor.flags[1][lx][ly] & 2) == 2 || (RSMapperClient.editor.mapEditor.flags[1][lx][ly] & 8) == 8) {
                                    ++plane;
                                }
                                byte overlayOnTile = RSMapperClient.editor.mapEditor.overlays[plane][lx][ly];
                                byte underlayOnTile = RSMapperClient.editor.mapEditor.underlays[plane][lx][ly];
                                byte shapeOnTile = RSMapperClient.editor.mapEditor.shapes[plane][lx][ly];
                                byte rotationOnTile = RSMapperClient.editor.mapEditor.rotations[plane][lx][ly];
                                byte sr = WorldmapDefinitions.findByteForShapeRotation(shapeOnTile, rotationOnTile);
                                if (plane > 0) {
                                    byte overlayOnBottomTile = RSMapperClient.editor.mapEditor.overlays[plane - 1][lx][ly];
                                    byte underlayOnBottomTile = RSMapperClient.editor.mapEditor.underlays[plane - 1][lx][ly];
                                    byte shapeOnBottomTile = RSMapperClient.editor.mapEditor.shapes[plane - 1][lx][ly];
                                    byte rotationOnBottomTile = RSMapperClient.editor.mapEditor.rotations[plane - 1][lx][ly];
                                    if ((RSMapperClient.editor.mapEditor.flags[1][lx][ly] & 2) != 2) {
                                        if (overlayOnBottomTile != 0 && overlayOnBottomTile != 42) {
                                            overlayOnTile = overlayOnBottomTile;
                                        } else if (overlayOnTile == 0 || overlayOnTile == 42) {
                                            overlayOnTile = 0;
                                            underlayOnTile = underlayOnBottomTile;
                                        }
                                    } else if (overlayOnTile == 0 || overlayOnTile == 42) {
                                        overlayOnTile = 0;
                                        underlayOnTile = underlayOnBottomTile;
                                    }
                                    if (underlayOnBottomTile != 0) {
                                        underlayOnTile = underlayOnBottomTile;
                                    }
                                    if ((RSMapperClient.editor.mapEditor.flags[1][lx][ly] & 2) != 2 && shapeOnBottomTile != 0 && shapeOnBottomTile != 12) {
                                        sr = WorldmapDefinitions.findByteForShapeRotation(shapeOnBottomTile, rotationOnBottomTile);
                                    }
                                }
                                byte overlay = overlayOnTile;
                                byte underlay = underlayOnTile;
                                int[][] objs = RSMapperClient.editor.objectEditor.getObjectsOnTile(new WorldTile(this.regionXWorldCoordinate + tileOnX, this.regionYWorldCoordinate + tileOnY, (RSMapperClient.editor.mapEditor.flags[1][lx][ly] & 8) == 8 ? plane - 1 : plane, false), false);
                                int count = 0;
                                int[][] nArray = objs;
                                int n2 = objs.length;
                                int n3 = 0;
                                while (n3 < n2) {
                                    obj = nArray[n3];
                                    if (obj[0] > 0) {
                                        ++count;
                                    }
                                    ++n3;
                                }
                                if (count == 0) {
                                    output.writeByte(9);
                                    output.writeByte(underlay);
                                    output.writeByte(overlay);
                                    output.writeByte(sr);
                                } else if (count == 1) {
                                    output.writeByte(25);
                                    output.writeByte(underlay);
                                    output.writeByte(overlay);
                                    output.writeByte(sr);
                                    output.writeByte(count);
                                    nArray = objs;
                                    n2 = objs.length;
                                    n3 = 0;
                                    while (n3 < n2) {
                                        obj = nArray[n3];
                                        if (obj[0] > 0) {
                                            output.writeShort(obj[0]);
                                            output.writeByte(WorldmapDefinitions.findByteForShapeRotation(obj[1], obj[2]));
                                            break block58;
                                        }
                                        ++n3;
                                    }
                                } else if (count > 1) {
                                    output.writeByte(25);
                                    output.writeByte(underlay);
                                    output.writeByte(overlay);
                                    output.writeByte(sr);
                                    output.writeByte(count);
                                    nArray = objs;
                                    n2 = objs.length;
                                    n3 = 0;
                                    while (n3 < n2) {
                                        obj = nArray[n3];
                                        if (obj[0] > 0) {
                                            output.writeShort(obj[0]);
                                            output.writeByte(WorldmapDefinitions.findByteForShapeRotation(obj[1], obj[2]));
                                        }
                                        ++n3;
                                    }
                                }
                                break block58;
                            }
                            int i_158_ = is.readUnsignedByte();
                            output.writeByte(i_158_);
                            if ((i_158_ & 1) == 0) {
                                boolean bool = (i_158_ & 2) == 0;
                                int i_159_ = i_158_ >> 2 & 0x3F;
                                if (i_159_ != 62) {
                                    if (i_159_ == 63) {
                                        i_159_ = is.readUnsignedByte();
                                        output.writeByte(i_159_);
                                    }
                                    if (!bool) {
                                        output.writeByte(is.readByte());
                                    }
                                }
                            } else {
                                int i_160_ = (i_158_ >> 1 & 3) + 1;
                                boolean bool = (i_158_ & 8) != 0;
                                hasObjects = (i_158_ & 0x10) != 0;
                                int i_162_ = 0;
                                while (i_162_ < i_160_) {
                                    output.writeByte(is.readUnsignedByte());
                                    if (bool) {
                                        output.writeByte(is.readUnsignedByte());
                                        output.writeByte(is.readUnsignedByte());
                                    }
                                    numObjects = 0;
                                    if (hasObjects) {
                                        numObjects = is.readUnsignedByte();
                                        output.writeByte(numObjects);
                                    }
                                    if (i_162_ == 0) {
                                        if (numObjects == 1) {
                                            output.writeShort(is.readUnsignedShort());
                                            output.writeByte(is.readByte());
                                        } else if (numObjects > 1) {
                                            i_167_ = 0;
                                            while (i_167_ < numObjects) {
                                                output.writeShort(is.readUnsignedShort());
                                                output.writeByte(is.readByte());
                                                ++i_167_;
                                            }
                                        }
                                    } else if (numObjects > 0) {
                                        i_168_ = 0;
                                        while (i_168_ < numObjects) {
                                            output.writeShort(is.readUnsignedShort());
                                            output.writeByte(is.readByte());
                                            ++i_168_;
                                        }
                                    }
                                    ++i_162_;
                                }
                            }
                        }
                        ++localY;
                    }
                    ++localX;
                }
            }
            try {
                byte[] data = new byte[output.getOffset()];
                output.setOffset(0);
                output.getBytes(data, 0, data.length);
                RSMapperClient.project.setDateModified();
                HomeMenu.writeProjectInfo(RSMapperClient.project.name, RSMapperClient.project);
                Cache.STORE.getIndexes()[23].putFile(this.area_archiveId, this.area_fileId, data);
                System.out.println("Packed worldmap area file " + this.area_archiveId + "_" + this.area_fileId);
            }
            catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to pack worldmap area file " + this.area_archiveId + "_" + this.area_fileId, "ERROR", 0);
                return;
            }
        }
    }

    public void export(String type, boolean compiled) {
        block91: {
            File file;
            byte[] data;
            block94: {
                block93: {
                    if (!type.equalsIgnoreCase("details")) break block93;
                    byte[] data2 = WorldmapEditor.getFile(this.details_archiveId, this.details_fileId);
                    if (data2 == null) {
                        JOptionPane.showMessageDialog(null, "No details file exists", "ERROR", 0);
                        return;
                    }
                    File file2 = null;
                    file2 = new File("data/projects/" + RSMapperClient.project.name + "/exports/" + RSMapperClient.regionId + "/");
                    if (!file2.exists()) {
                        file2.mkdirs();
                    }
                    file2 = new File(String.valueOf(file2.toString()) + "/" + this.details_archiveId + "_" + this.details_fileId + "_details" + (compiled ? "" : "(s).txt"));
                    if (compiled) {
                        try {
                            Throwable throwable = null;
                            Object var6_19 = null;
                            try (FileOutputStream fos = new FileOutputStream(file2);){
                                fos.write(data2);
                                fos.close();
                                JOptionPane.showMessageDialog(null, "Compiled worldmap details file " + this.details_archiveId + "_" + this.details_fileId + " to " + file2.toString(), "SUCCESS", 1);
                                break block91;
                            }
                            catch (Throwable throwable2) {
                                if (throwable == null) {
                                    throwable = throwable2;
                                } else if (throwable != throwable2) {
                                    throwable.addSuppressed(throwable2);
                                }
                                throw throwable;
                            }
                        }
                        catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        try {
                            Throwable e = null;
                            Object var6_21 = null;
                            try (FileWriter writer = new FileWriter(file2);){
                                InputStream buffer = new InputStream(data2);
                                String archivename = buffer.readString();
                                writer.write("Area Archive Name: " + archivename + "\n");
                                String displayName = buffer.readString();
                                writer.write("Area Display Name: " + displayName + "\n");
                                int center = buffer.readInt();
                                writer.write("Center Location Hash: " + center + " (" + (center >> 14 & 0x3FFF) + ", " + (center & 0x3FFF) + ")\n");
                                int emptySpace = buffer.readInt();
                                writer.write("Empty Space: " + emptySpace + "\n");
                                boolean accessibleLinks = buffer.readUnsignedByte() == 1;
                                writer.write("Accessible Links: " + accessibleLinks + "\n");
                                int zoom = buffer.readUnsignedByte();
                                writer.write("Zoom on Load: " + zoom + "\n");
                                int unknown = buffer.readUnsignedByte();
                                writer.write("Unknown: " + unknown + "\n");
                                int planes = buffer.readUnsignedByte();
                                writer.write("Planes: " + planes + "\n");
                                writer.write("for(int i = 0; i < planes; i++) { \n");
                                int i2 = 0;
                                while (i2 < planes) {
                                    writer.write("\ti: " + i2 + "\n");
                                    int plane = buffer.readUnsignedByte();
                                    int minX = buffer.readUnsignedShort();
                                    int minY = buffer.readUnsignedShort();
                                    int maxX = buffer.readUnsignedShort();
                                    int maxY = buffer.readUnsignedShort();
                                    writer.write("\tplane[B]: " + plane + "\n");
                                    writer.write("\tbottom X,Y[S][S]: (" + minX + ", " + minY + ")\n");
                                    writer.write("\ttop X,Y[S][S]: (" + maxX + ", " + maxY + ")\n");
                                    minX = buffer.readUnsignedShort();
                                    minY = buffer.readUnsignedShort();
                                    maxX = buffer.readUnsignedShort();
                                    maxY = buffer.readUnsignedShort();
                                    writer.write("\tbest bottom X,Y[S][S]: (" + minX + ", " + minY + ")\n");
                                    writer.write("\tbest top X,Y[S][S]: (" + maxX + ", " + maxY + ")\n");
                                    writer.write("\t---------------------\n");
                                    ++i2;
                                }
                                writer.write("}\n");
                                writer.close();
                                JOptionPane.showMessageDialog(null, "Wrote worldmap details source file " + this.details_archiveId + "_" + this.details_fileId + " to " + file2.toString(), "SUCCESS", 1);
                                break block91;
                            }
                            catch (Throwable throwable) {
                                if (e == null) {
                                    e = throwable;
                                } else if (e != throwable) {
                                    e.addSuppressed(throwable);
                                }
                                throw e;
                            }
                        }
                        catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    break block91;
                }
                if (!type.equalsIgnoreCase("area")) break block91;
                data = WorldmapEditor.getFile(this.area_archiveId, this.area_fileId);
                if (data == null) {
                    JOptionPane.showMessageDialog(null, "No area file exists", "ERROR", 0);
                    return;
                }
                file = null;
                file = new File("data/projects/" + RSMapperClient.project.name + "/exports/" + RSMapperClient.regionId + "/");
                if (!file.exists()) {
                    file.mkdirs();
                }
                file = new File(String.valueOf(file.toString()) + "/" + this.area_archiveId + "_" + this.area_fileId + "_area" + (compiled ? "" : "(s).txt"));
                if (!compiled) break block94;
                try {
                    Throwable e = null;
                    Object var6_23 = null;
                    try (FileOutputStream fos = new FileOutputStream(file);){
                        fos.write(data);
                        fos.close();
                        JOptionPane.showMessageDialog(null, "Compiled worldmap area file " + this.area_archiveId + "_" + this.area_fileId + " to " + file.toString(), "SUCCESS", 1);
                        break block91;
                    }
                    catch (Throwable throwable) {
                        if (e == null) {
                            e = throwable;
                        } else if (e != throwable) {
                            e.addSuppressed(throwable);
                        }
                        throw e;
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                break block91;
            }
            try {
                Throwable e = null;
                Object var6_25 = null;
                try (FileWriter writer = new FileWriter(file);){
                    InputStream buffer = new InputStream(data);
                    int underlayPaletteSize = buffer.readUnsignedByte();
                    writer.write("[B]underlayPaletteSize: " + underlayPaletteSize + "\n");
                    int[] underlayPalette = new int[underlayPaletteSize];
                    writer.write("for(int i = 0; i < underlayPaletteSize; i++) { \n");
                    int i_182_ = 0;
                    while (i_182_ < underlayPaletteSize) {
                        underlayPalette[i_182_] = buffer.readUnsignedByte();
                        writer.write("[B]underlayPalette[" + i_182_ + "]: " + underlayPalette[i_182_] + "\n");
                        ++i_182_;
                    }
                    writer.write("}\n");
                    int overlayPaletteSize = buffer.readUnsignedByte();
                    writer.write("[B]overlayPaletteSize: " + overlayPaletteSize + "\n");
                    int[] overlayPalette = new int[overlayPaletteSize];
                    writer.write("for(int i = 0; i < overlayPalette; i++) { \n");
                    int i_185_ = 0;
                    while (i_185_ < overlayPaletteSize) {
                        overlayPalette[i_185_] = buffer.readUnsignedByte();
                        writer.write("[B]overlayPalette[" + i_185_ + "]: " + overlayPalette[i_185_] + "\n");
                        ++i_185_;
                    }
                    writer.write("}\n");
                    writer.write("While offset is less than length of file: decode terrain and objects--->\n");
                    int iters = 0;
                    while (buffer.getOffset() < buffer.getBuffer().length) {
                        writer.write("While loop iteration #: " + iters + "\n");
                        int condition = buffer.readUnsignedByte();
                        writer.write("[B]Condition: " + condition + " (" + (condition == 0 ? "by tile" : "by chunk") + ")\n");
                        int regionLocalX = buffer.readUnsignedByte();
                        int regionLocalY = buffer.readUnsignedByte();
                        writer.write("[B][B]Region Local Coords: (" + regionLocalX + ", " + regionLocalY + ")\n");
                        int i_194_ = 0;
                        int i_195_ = 0;
                        if (condition != 0) {
                            i_194_ = buffer.readUnsignedByte();
                            i_195_ = buffer.readUnsignedByte();
                            writer.write("CONDITION IS 0: [B][B]Chunk Coords: (" + i_194_ + ", " + i_195_ + ")\n");
                        }
                        int localX = 0;
                        while (localX < (condition == 0 ? 64 : 8)) {
                            int localY = 0;
                            while (localY < (condition == 0 ? 64 : 8)) {
                                block96: {
                                    int i_158_;
                                    boolean hasObjects;
                                    block97: {
                                        block95: {
                                            int xWorldCoordinate = condition == 0 ? regionLocalX * 64 + localX : regionLocalX * 64 + i_194_ * 8 + localX;
                                            int yWorldCoordinate = condition == 0 ? regionLocalY * 64 + localY : regionLocalY * 64 + i_195_ * 8 + localY;
                                            int tileOnX = xWorldCoordinate - this.regionXWorldCoordinate;
                                            int tileOnY = yWorldCoordinate - this.regionYWorldCoordinate;
                                            if (this.regionXWorldCoordinate + tileOnX < Utils.getRegionCoordX(this.regionId) || this.regionXWorldCoordinate + tileOnX >= Utils.getRegionCoordX(this.regionId) + 64 || this.regionYWorldCoordinate + tileOnY < Utils.getRegionCoordY(this.regionId) || this.regionYWorldCoordinate + tileOnY >= Utils.getRegionCoordY(this.regionId) + 64) break block95;
                                            writer.write("########## BEGIN COORDINATE/TILE: tile(" + tileOnX + ", " + tileOnY + ") - coord(" + (this.regionXWorldCoordinate + tileOnX) + ", " + (this.regionYWorldCoordinate + tileOnY) + ") - posHash:" + (tileOnX + tileOnY * this.totalXTiles) + "\n");
                                            int mask = buffer.readUnsignedByte();
                                            writer.write("[B]mask: " + mask + "\n");
                                            writer.write("(mask & 0x1) == " + (mask & 1) + "\n");
                                            if ((mask & 1) == 0) {
                                                boolean setUnderlay = (mask & 2) == 0;
                                                writer.write("setUnderlay: " + setUnderlay + "\n");
                                                int textureId = mask >> 2 & 0x3F;
                                                writer.write("textureId: " + textureId + "\n");
                                                if (textureId != 62) {
                                                    if (textureId == 63) {
                                                        textureId = buffer.readUnsignedByte();
                                                        writer.write("[B]textureId: " + textureId + " (because original textureId == 63)\n");
                                                    } else if (setUnderlay) {
                                                        textureId = underlayPalette[textureId];
                                                        writer.write("textureId as underlay: " + textureId + " (from underlayPalette, because setUnderlay)\n");
                                                    } else {
                                                        textureId = overlayPalette[textureId];
                                                        writer.write("textureId as overlay: " + textureId + " (from overlayPalette, because !setUnderlay and != 63)\n");
                                                    }
                                                    int posHash = tileOnX + tileOnY * this.totalXTiles;
                                                    if (setUnderlay) {
                                                        writer.write("worldmapUnderlays[posHash] = " + textureId + " (textureId, because setUnderlay)\n");
                                                        writer.write("worldmapOverlays[posHash] = 0 (because setUnderlay)\n");
                                                    } else {
                                                        writer.write("worldmapOverlays[posHash] = " + textureId + " (textureId, because !setUnderlay)\n");
                                                        writer.write("worldmapShapeAndRotations[posHash] = 0 (because !setUnderlay)\n");
                                                        writer.write("[B]worldmapUnderlays[posHash] = " + buffer.readByte() + " (because !setUnderlay)\n");
                                                    }
                                                }
                                            } else {
                                                int numIterations = (mask >> 1 & 3) + 1;
                                                writer.write("numIterations: " + numIterations + " ((mask >> 1 & 0x3) + 1)\n");
                                                boolean setOverlay = (mask & 8) != 0;
                                                writer.write("setOverlay: " + setOverlay + " ((mask & 0x8) != 0)\n");
                                                hasObjects = (mask & 0x10) != 0;
                                                writer.write("hasObjects: " + hasObjects + " ((mask & 0x10) != 0)\n");
                                                writer.write("for(int i = 0; i < numIterations; i++) { \n");
                                                int iteration = 0;
                                                while (iteration < numIterations) {
                                                    writer.write("\t------------------------iteration: " + iteration + "\n");
                                                    int underlay = buffer.readUnsignedByte();
                                                    writer.write("\t[B]underlay: " + underlay + "\n");
                                                    int overlay = 0;
                                                    int shapeRotationHash = 0;
                                                    if (setOverlay) {
                                                        overlay = buffer.readUnsignedByte();
                                                        shapeRotationHash = buffer.readUnsignedByte();
                                                        writer.write("\t[B]overlay: " + overlay + " (because setOverlay)\n");
                                                        writer.write("\t[B]shapeRotationHash: " + shapeRotationHash + " (because setOverlay)\n");
                                                    }
                                                    int numObjects = 0;
                                                    if (hasObjects) {
                                                        numObjects = buffer.readUnsignedByte();
                                                        writer.write("\t[B]i_66_: " + numObjects + " (because hasObjects)\n");
                                                    }
                                                    if (iteration == 0) {
                                                        writer.write("\t########## BECAUSE iteration == 0: --> \n");
                                                        int posHash = tileOnX + tileOnY * this.totalXTiles;
                                                        if (posHash >= 0) {
                                                            writer.write("\tworldmapUnderlays[posHash] = " + underlay + " (underlay, because posHash >= 0)\n");
                                                            writer.write("\tworldmapOverlays[posHash] = " + overlay + " (overlay, because posHash >= 0)\n");
                                                            writer.write("\tworldmapShapeAndRotations[posHash] = " + shapeRotationHash + " (shapeRotationHash, because posHash >= 0)\n");
                                                        }
                                                        if (numObjects == 1) {
                                                            int objectId = buffer.readUnsignedShort() + 1;
                                                            byte typeRotation = (byte)buffer.readByte();
                                                            writer.write("\t[S]worldmapObjectIds[posHash] = " + objectId + " (objectId, because numObjects == 1)\n");
                                                            writer.write("\t[B]worldmapObjectOrientations[posHash] = " + typeRotation + " (typeRotation, because numObjects == 1)\n");
                                                        } else if (numObjects > 1) {
                                                            writer.write("\tworldmapObjectIds[posHash] = -1 (because numObjects > 1)\n");
                                                            int[] ses = new int[numObjects];
                                                            byte[] bs = new byte[numObjects];
                                                            writer.write("\tfor(int i = 0; i < numObjects; i++) { \n");
                                                            int i_167_ = 0;
                                                            while (i_167_ < numObjects) {
                                                                ses[i_167_] = buffer.readUnsignedShort();
                                                                bs[i_167_] = (byte)buffer.readByte();
                                                                writer.write("\t\t[S]ses[" + i_167_ + "] = " + ses[i_167_] + "\n");
                                                                writer.write("\t\t[B]bs[" + i_167_ + "] = " + bs[i_167_] + "\n");
                                                                ++i_167_;
                                                            }
                                                            writer.write("\t}\n");
                                                        }
                                                    } else {
                                                        writer.write("\t########## BECAUSE iteration NOT EQUAL 0: --> \n");
                                                        int[] ses = null;
                                                        byte[] bs = null;
                                                        if (numObjects > 0) {
                                                            ses = new int[numObjects];
                                                            bs = new byte[numObjects];
                                                            writer.write("\tfor(int i = 0; i < numObjects; i++) { (because numObjects > 0)\n");
                                                            int i_168_ = 0;
                                                            while (i_168_ < numObjects) {
                                                                ses[i_168_] = buffer.readUnsignedShort();
                                                                bs[i_168_] = (byte)buffer.readByte();
                                                                writer.write("\t\t[S]ses[" + i_168_ + "] = " + ses[i_168_] + "\n");
                                                                writer.write("\t\t[B]bs[" + i_168_ + "] = " + bs[i_168_] + "\n");
                                                                ++i_168_;
                                                            }
                                                            writer.write("\t}\n");
                                                        }
                                                        if (iteration - 1 >= 0 && regionLocalX - (this.regionXWorldCoordinate >> 6) >= 0 && regionLocalY - (this.regionYWorldCoordinate >> 6) >= 0) {
                                                            writer.write("HIT LAST CONDITION: iteration = " + iteration + " - relevant coords(" + (regionLocalX - (this.regionXWorldCoordinate >> 6)) + ", " + (regionLocalY - (this.regionYWorldCoordinate >> 6)) + ")\n");
                                                        }
                                                    }
                                                    ++iteration;
                                                }
                                                writer.write("}\n");
                                            }
                                            break block96;
                                        }
                                        i_158_ = buffer.readUnsignedByte();
                                        if ((i_158_ & 1) != 0) break block97;
                                        boolean bool = (i_158_ & 2) == 0;
                                        int i_159_ = i_158_ >> 2 & 0x3F;
                                        if (i_159_ == 62) break block96;
                                        if (i_159_ == 63) {
                                            i_159_ = buffer.readUnsignedByte();
                                        }
                                        if (bool) break block96;
                                        buffer.readByte();
                                        break block96;
                                    }
                                    int i_160_ = (i_158_ >> 1 & 3) + 1;
                                    boolean bool = (i_158_ & 8) != 0;
                                    hasObjects = (i_158_ & 0x10) != 0;
                                    int i_162_ = 0;
                                    while (i_162_ < i_160_) {
                                        buffer.readUnsignedByte();
                                        if (bool) {
                                            buffer.readUnsignedByte();
                                            buffer.readUnsignedByte();
                                        }
                                        int numObjects = 0;
                                        if (hasObjects) {
                                            numObjects = buffer.readUnsignedByte();
                                        }
                                        if (i_162_ == 0) {
                                            if (numObjects == 1) {
                                                buffer.readUnsignedShort();
                                                buffer.readByte();
                                            } else if (numObjects > 1) {
                                                int i_167_ = 0;
                                                while (i_167_ < numObjects) {
                                                    buffer.readUnsignedShort();
                                                    buffer.readByte();
                                                    ++i_167_;
                                                }
                                            }
                                        } else if (numObjects > 0) {
                                            int i_168_ = 0;
                                            while (i_168_ < numObjects) {
                                                buffer.readUnsignedShort();
                                                buffer.readByte();
                                                ++i_168_;
                                            }
                                        }
                                        ++i_162_;
                                    }
                                }
                                ++localY;
                            }
                            ++localX;
                        }
                        ++iters;
                    }
                    writer.write("}\n");
                    writer.close();
                }
                catch (Throwable throwable) {
                    if (e == null) {
                        e = throwable;
                    } else if (e != throwable) {
                        e.addSuppressed(throwable);
                    }
                    throw e;
                }
                JOptionPane.showMessageDialog(null, "Wrote worldmap area source file " + this.area_archiveId + "_" + this.area_fileId + " to " + file.toString(), "SUCCESS", 1);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void exportConverted(String type) {
        block31: {
            if (type.equalsIgnoreCase("details") || !type.equalsIgnoreCase("area")) break block31;
            byte[] data = WorldmapEditor.getFile(this.area_archiveId, this.area_fileId);
            if (data == null) {
                JOptionPane.showMessageDialog(null, "No area file exists", "ERROR", 0);
                return;
            }
            InputStream is = new InputStream(data);
            OutputStream output = new OutputStream();
            int underlayPaletteSize = is.readUnsignedByte();
            output.writeByte(underlayPaletteSize);
            int[] underlayPalette = new int[underlayPaletteSize];
            int i_182_ = 0;
            while (i_182_ < underlayPaletteSize) {
                underlayPalette[i_182_] = is.readUnsignedByte();
                output.writeByte(underlayPalette[i_182_]);
                ++i_182_;
            }
            int overlayPaletteSize = is.readUnsignedByte();
            output.writeByte(overlayPaletteSize);
            int[] overlayPalette = new int[overlayPaletteSize];
            int i_185_ = 0;
            while (i_185_ < overlayPaletteSize) {
                overlayPalette[i_185_] = is.readUnsignedByte();
                output.writeByte(overlayPalette[i_185_]);
                ++i_185_;
            }
            while (is.getOffset() < is.getBuffer().length) {
                int condition = is.readUnsignedByte();
                output.writeByte(condition);
                int regionLocalX = is.readUnsignedByte();
                int regionLocalY = is.readUnsignedByte();
                output.writeByte(regionLocalX);
                output.writeByte(regionLocalY);
                int i_194_ = 0;
                int i_195_ = 0;
                if (condition != 0) {
                    i_194_ = is.readUnsignedByte();
                    i_195_ = is.readUnsignedByte();
                    output.writeByte(i_194_);
                    output.writeByte(i_195_);
                }
                int localX = 0;
                while (localX < (condition == 0 ? 64 : 8)) {
                    int localY = 0;
                    while (localY < (condition == 0 ? 64 : 8)) {
                        block33: {
                            int i_158_;
                            block32: {
                                i_158_ = is.readUnsignedByte();
                                output.writeByte(i_158_);
                                if ((i_158_ & 1) != 0) break block32;
                                boolean bool = (i_158_ & 2) == 0;
                                int i_159_ = i_158_ >> 2 & 0x3F;
                                if (i_159_ == 62) break block33;
                                if (i_159_ == 63) {
                                    i_159_ = is.readUnsignedByte();
                                    output.writeByte(i_159_);
                                }
                                if (bool) break block33;
                                output.writeByte(is.readByte());
                                break block33;
                            }
                            int i_160_ = (i_158_ >> 1 & 3) + 1;
                            boolean bool = (i_158_ & 8) != 0;
                            boolean hasObjects = (i_158_ & 0x10) != 0;
                            int i_162_ = 0;
                            while (i_162_ < i_160_) {
                                output.writeByte(is.readUnsignedByte());
                                if (bool) {
                                    output.writeByte(is.readUnsignedByte());
                                    output.writeByte(is.readUnsignedByte());
                                }
                                int numObjects = 0;
                                if (hasObjects) {
                                    numObjects = is.readUnsignedByte();
                                    output.writeByte(numObjects);
                                }
                                if (i_162_ == 0) {
                                    if (numObjects == 1) {
                                        output.writeBigSmart(is.readUnsignedShort());
                                        output.writeByte(is.readByte());
                                    } else if (numObjects > 1) {
                                        int i_167_ = 0;
                                        while (i_167_ < numObjects) {
                                            output.writeBigSmart(is.readUnsignedShort());
                                            output.writeByte(is.readByte());
                                            ++i_167_;
                                        }
                                    }
                                } else if (numObjects > 0) {
                                    int i_168_ = 0;
                                    while (i_168_ < numObjects) {
                                        output.writeBigSmart(is.readUnsignedShort());
                                        output.writeByte(is.readByte());
                                        ++i_168_;
                                    }
                                }
                                ++i_162_;
                            }
                        }
                        ++localY;
                    }
                    ++localX;
                }
            }
            File file = null;
            file = new File("data/projects/" + RSMapperClient.project.name + "/exports/" + RSMapperClient.regionId + "/");
            if (!file.exists()) {
                file.mkdirs();
            }
            file = new File(String.valueOf(file.toString()) + "/" + this.area_archiveId + "_" + this.area_fileId + "_details_CONVERTED");
            try {
                Throwable regionLocalX = null;
                Object var11_16 = null;
                try (FileOutputStream fos = new FileOutputStream(file);){
                    fos.write(data);
                    fos.close();
                    Node_Sub7.writeToConsole((byte)43, "Exported converted worldmap details file " + this.area_archiveId + "_" + this.area_fileId + " to " + file.toString());
                }
                catch (Throwable throwable) {
                    if (regionLocalX == null) {
                        regionLocalX = throwable;
                    } else if (regionLocalX != throwable) {
                        regionLocalX.addSuppressed(throwable);
                    }
                    throw regionLocalX;
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

