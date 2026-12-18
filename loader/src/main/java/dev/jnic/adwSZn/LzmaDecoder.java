package dev.jnic.adwSZn;

import java.io.IOException;

public final class LzmaDecoder extends LzmaModel {
   private SlidingWindow window;
   final RangeCoder rangeDecoder;
   private final LiteralModelSet literalModels;
   private final LengthDecoder matchLenDecoder = new LengthDecoder(this, (byte)0);
   private final LengthDecoder repLenDecoder = new LengthDecoder(this, (byte)0);

   public LzmaDecoder(SlidingWindow var1, RangeCoder var2, int var3, int var4, int var5) {
      super(var5);
      this.window = var1;
      this.rangeDecoder = var2;
      this.literalModels = new LiteralModelSet(this, var3, var4);
      this.reset();
   }

   @Override
   public final void reset() {
      super.reset();
      this.literalModels.reset();
      this.matchLenDecoder.reset();
      this.repLenDecoder.reset();
   }

   public final void decodeChunk() throws IOException {
      SlidingWindow var1 = this.window;
      if (this.window.pendingLength > 0) {
         var1.copyMatch(var1.pendingDistance, var1.pendingLength);
      }

      while (true) {
         var1 = this.window;
         if (this.window.writePos >= var1.copyLimit) {
            this.rangeDecoder.normalize();
            return;
         }

         int var9 = this.window.writePos & this.posStateMask;
         if (this.rangeDecoder.decodeBit(this.isMatch[this.state.state], var9) == 0) {
            LiteralModelSet var13 = this.literalModels;
            int var18 = var13.decoder.window.getByteAtDistance(0);
            int var25 = var13.decoder.window.writePos;
            int var29 = var18 >> 8 - var13.indexShift;
            int var31 = (var25 & var13.indexMask) << var13.indexShift;
            var18 = var29 + var31;
            LiteralModel var24 = var13.models[var18];
            var18 = 1;
            if (var24.modelSet.decoder.state.state < 7) {
               while ((var18 = var18 << 1 | var24.modelSet.decoder.rangeDecoder.decodeBit(var24.probs, var18)) < 256) {
               }
            } else {
               var25 = var24.modelSet.decoder.window.getByteAtDistance(var24.modelSet.decoder.repDistances[0]);
               var29 = 256;

               do {
                  var31 = (var25 <<= 1) & var29;
                  int var33 = var24.modelSet.decoder.rangeDecoder.decodeBit(var24.probs, var29 + var31 + var18);
                  var18 = var18 << 1 | var33;
                  var29 &= 0 - var33 ^ ~var31;
               } while (var18 < 256);
            }

            int var14 = (byte)var18;
            SlidingWindow var21 = var24.modelSet.decoder.window;
            var24.modelSet.decoder.window.buffer[var21.writePos++] = (byte)var14;
            if (var21.maxWritePos < var21.writePos) {
               var21.maxWritePos = var21.writePos;
            }

            LzmaState var27 = var24.modelSet.decoder.state;
            if (var24.modelSet.decoder.state.state <= 3) {
               var27.state = 0;
            } else if (var27.state <= 9) {
               var27.state -= 3;
            } else {
               var27.state -= 6;
            }
         } else {
            int var34;
            if (this.rangeDecoder.decodeBit(this.isRep, this.state.state) == 0) {
               int var2 = var9;
               LzmaDecoder var10 = this;
               this.state.state = this.state.state < 7 ? 7 : 10;
               var10.repDistances[3] = var10.repDistances[2];
               var10.repDistances[2] = var10.repDistances[1];
               var10.repDistances[1] = var10.repDistances[0];
               int var3 = var10.matchLenDecoder.decodeLength(var2);
               int var5 = var3;
               if ((var2 = var10.rangeDecoder.decodeBitTree(var10.posSlotDecoder[var3 < 6 ? var5 - 2 : 3])) < 4) {
                  var10.repDistances[0] = var2;
               } else {
                  int var4 = (var2 >> 1) - 1;
                  var10.repDistances[0] = (2 | var2 & 1) << var4;
                  if (var2 < 14) {
                     var10.repDistances[0] = var10.repDistances[0] | var10.rangeDecoder.decodeReverseBitTree(var10.posDecoders[var2 - 4]);
                  } else {
                     int var6 = var4 - 4;
                     RangeCoder var28 = var10.rangeDecoder;
                     int var7 = 0;

                     do {
                        var28.normalize();
                        var28.range >>>= 1;
                        var2 = var28.code - var28.range >>> 31;
                        var28.code = var28.code - (var28.range & var2 - 1);
                        var7 = var7 << 1 | 1 - var2;
                     } while (--var6 != 0);

                     var10.repDistances[0] = var10.repDistances[0] | var7 << 4;
                     var10.repDistances[0] = var10.repDistances[0] | var10.rangeDecoder.decodeReverseBitTree(var10.posAlignDecoder);
                  }
               }

               var34 = var3;
            } else {
               label120: {
                  int var17 = var9;
                  LzmaDecoder var11 = this;
                  if (this.rangeDecoder.decodeBit(var11.isRepG0, var11.state.state) == 0) {
                     if (var11.rangeDecoder.decodeBit(var11.isRep0Long[var11.state.state], var17) == 0) {
                        var11.state.state = var11.state.state < 7 ? 9 : 11;
                        var34 = 1;
                        break label120;
                     }
                  } else {
                     int var22;
                     if (var11.rangeDecoder.decodeBit(var11.isRepG1, var11.state.state) == 0) {
                        var22 = var11.repDistances[1];
                     } else {
                        if (var11.rangeDecoder.decodeBit(var11.isRepG2, var11.state.state) == 0) {
                           var22 = var11.repDistances[2];
                        } else {
                           var22 = var11.repDistances[3];
                           var11.repDistances[3] = var11.repDistances[2];
                        }

                        var11.repDistances[2] = var11.repDistances[1];
                     }

                     var11.repDistances[1] = var11.repDistances[0];
                     var11.repDistances[0] = var22;
                  }

                  var11.state.state = var11.state.state < 7 ? 8 : 11;
                  var34 = var11.repLenDecoder.decodeLength(var17);
               }
            }

            int var12 = var34;
            this.window.copyMatch(this.repDistances[0], var12);
         }
      }
   }
}
