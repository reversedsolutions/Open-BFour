package dev.jnic.adwSZn;

import java.io.IOException;

public final class RangeDecoder extends RangeCoder {
   public final byte[] data = new byte[65531];
   public int position = this.data.length;

   @Override
   public final void normalize() throws IOException {
      if ((this.range & 0xFF000000) == 0) {
         try {
            this.code = this.code << 8 | this.data[this.position++] & 255;
            this.range <<= 8;
         } catch (ArrayIndexOutOfBoundsException var1) {
            throw new IOException();
         }
      }
   }
}
