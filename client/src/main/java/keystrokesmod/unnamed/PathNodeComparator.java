package keystrokesmod.unnamed;

import java.util.Comparator;

public class PathNodeComparator implements Comparator {
   public PathNodeComparator() {
   }

   @Override
   public int compare(Object var1, Object var2) {
      PathNode var3 = (PathNode)var1;
      PathNode var4 = (PathNode)var2;
      return (int)(var3.getHCost() + var3.getFCost() - (var4.getHCost() + var4.getFCost()));
   }

   public PathNodeComparator(PathComparatorSyntheticMarker var1) {
      this();
   }
}
