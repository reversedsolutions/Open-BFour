package dev.jnic.adwSZn;

import java.util.Arrays;

abstract class LengthModel {
   final short[] choice = new short[2];
   final short[][] lowCoder = new short[16][8];
   final short[][] midCoder = new short[16][8];
   final short[] highCoder = new short[256];

   final void reset() {
      Arrays.fill(this.choice, (short)1024);

      for (int var1 = 0; var1 < this.lowCoder.length; var1++) {
         Arrays.fill(this.lowCoder[var1], (short)1024);
      }

      for (int var2 = 0; var2 < this.lowCoder.length; var2++) {
         Arrays.fill(this.midCoder[var2], (short)1024);
      }

      Arrays.fill(this.highCoder, (short)1024);
   }
}
