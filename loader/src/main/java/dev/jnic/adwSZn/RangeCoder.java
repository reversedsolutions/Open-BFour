package dev.jnic.adwSZn;

import java.io.IOException;

public abstract class RangeCoder {
   public int range = 0;
   public int code = 0;

   public abstract void normalize() throws IOException;

   public final int decodeBit(short[] var1, int var2) throws IOException {
      this.normalize();
      int var3 = var1[var2];
      int var4 = (this.range >>> 11) * var3;
      int var5;
      if ((this.code ^ Integer.MIN_VALUE) < (var4 ^ Integer.MIN_VALUE)) {
         this.range = var4;
         var1[var2] = (short)(var3 + (2048 - var3 >>> 5));
         var5 = 0;
      } else {
         this.range -= var4;
         this.code -= var4;
         var1[var2] = (short)(var3 - (var3 >>> 5));
         var5 = 1;
      }

      return var5;
   }

   public final int decodeBitTree(short[] var1) throws IOException {
      int var2 = 1;

      while ((var2 = var2 << 1 | this.decodeBit(var1, var2)) < var1.length) {
      }

      return var2 - var1.length;
   }

   public final int decodeReverseBitTree(short[] var1) throws IOException {
      int var2 = 1;
      int var3 = 0;
      int var4 = 0;

      do {
         int var5 = this.decodeBit(var1, var2);
         var2 = var2 << 1 | var5;
         var4 |= var5 << var3++;
      } while (var2 < var1.length);

      return var4;
   }
}
