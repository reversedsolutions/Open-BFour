package dev.jnic.adwSZn;

import java.io.IOException;

final class LengthDecoder extends LengthModel {
   private LzmaDecoder decoder;

   private LengthDecoder(LzmaDecoder var1) {
      super();
      this.decoder = var1;
   }

   final int decodeLength(int var1) throws IOException {
      if (this.decoder.rangeDecoder.decodeBit(this.choice, 0) == 0) {
         return this.decoder.rangeDecoder.decodeBitTree(this.lowCoder[var1]) + 2;
      } else {
         return this.decoder.rangeDecoder.decodeBit(this.choice, 1) == 0
            ? this.decoder.rangeDecoder.decodeBitTree(this.midCoder[var1]) + 2 + 8
            : this.decoder.rangeDecoder.decodeBitTree(this.highCoder) + 2 + 8 + 8;
      }
   }

   LengthDecoder(LzmaDecoder var1, byte var2) {
      this(var1);
   }
}
