package dev.jnic.adwSZn;

import java.util.Arrays;

abstract class BitModel {
   final short[] probs = new short[768];

   final void reset() {
      Arrays.fill(this.probs, (short)1024);
   }
}
