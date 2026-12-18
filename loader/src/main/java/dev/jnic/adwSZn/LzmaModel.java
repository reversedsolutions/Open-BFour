package dev.jnic.adwSZn;

import java.util.Arrays;

abstract class LzmaModel {
   final int posStateMask;
   final int[] repDistances = new int[4];
   final LzmaState state = new LzmaState();
   final short[][] isMatch = new short[12][16];
   final short[] isRep = new short[12];
   final short[] isRepG0 = new short[12];
   final short[] isRepG1 = new short[12];
   final short[] isRepG2 = new short[12];
   final short[][] isRep0Long = new short[12][16];
   final short[][] posSlotDecoder = new short[4][64];
   final short[][] posDecoders = new short[][]{
      new short[2], new short[2], new short[4], new short[4], new short[8], new short[8], new short[16], new short[16], new short[32], new short[32]
   };
   final short[] posAlignDecoder = new short[16];

   LzmaModel(int var1) {
      this.posStateMask = (1 << var1) - 1;
   }

   void reset() {
      this.repDistances[0] = 0;
      this.repDistances[1] = 0;
      this.repDistances[2] = 0;
      this.repDistances[3] = 0;
      this.state.state = 0;

      for (int var1 = 0; var1 < this.isMatch.length; var1++) {
         Arrays.fill(this.isMatch[var1], (short)1024);
      }

      Arrays.fill(this.isRep, (short)1024);
      Arrays.fill(this.isRepG0, (short)1024);
      Arrays.fill(this.isRepG1, (short)1024);
      Arrays.fill(this.isRepG2, (short)1024);

      for (int var2 = 0; var2 < this.isRep0Long.length; var2++) {
         Arrays.fill(this.isRep0Long[var2], (short)1024);
      }

      for (int var3 = 0; var3 < this.posSlotDecoder.length; var3++) {
         Arrays.fill(this.posSlotDecoder[var3], (short)1024);
      }

      for (int var4 = 0; var4 < this.posDecoders.length; var4++) {
         Arrays.fill(this.posDecoders[var4], (short)1024);
      }

      Arrays.fill(this.posAlignDecoder, (short)1024);
   }
}
