package dev.jnic.adwSZn;

abstract class ModelIndex {
   final int indexShift;
   final int indexMask;

   ModelIndex(int var1, int var2) {
      this.indexShift = var1;
      this.indexMask = (1 << var2) - 1;
   }
}
