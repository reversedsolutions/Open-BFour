package keystrokesmod.unnamed;

import java.util.ArrayList;

public class PathNode {
   public PathNode parent;
   public ArrayList path;
   public double gCost;
   public double hCost;
   public Vec3d position;
   public double fCost;

   public Vec3d getPosition() {
      return this.position;
   }

   public double getGCost() {
      return this.gCost;
   }

   public double getFCost() {
      return this.fCost;
   }

   public void setFCost(double var1) {
      this.fCost = var1;
   }

   public void setParent(PathNode var1) {
      this.parent = var1;
   }

   public double getHCost() {
      return this.hCost;
   }

   public void setPath(ArrayList var1) {
      this.path = var1;
   }

   public void setGCost(double var1) {
      this.gCost = var1;
   }

   public void setPosition(Vec3d var1) {
      this.position = var1;
   }

   public PathNode(Vec3d var1, PathNode var2, ArrayList var3, double var4, double var6, double var8) {
      this.position = var1;
      this.parent = var2;
      this.path = var3;
      this.hCost = var4;
      this.gCost = var6;
      this.fCost = var8;
   }

   public void setHCost(double var1) {
      this.hCost = var1;
   }

   public PathNode getParent() {
      return this.parent;
   }

   public ArrayList getPath() {
      return this.path;
   }
}
