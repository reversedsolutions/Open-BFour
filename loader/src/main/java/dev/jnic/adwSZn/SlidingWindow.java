package dev.jnic.adwSZn;

import java.io.IOException;

public final class SlidingWindow {
   public final byte[] buffer;
   public final int capacity;
   public int outputPos = 0;
   public int writePos = 0;
   public int maxWritePos = 0;
   public int copyLimit = 0;
   public int pendingLength = 0;
   public int pendingDistance = 0;
   private static boolean assertionsEnabled = !SlidingWindow.class.desiredAssertionStatus();

   public SlidingWindow(int var1, byte[] var2) {
      this.capacity = var1;
      this.buffer = new byte[this.capacity];
      if (var2 != null) {
         this.writePos = Math.min(var2.length, var1);
         this.maxWritePos = this.writePos;
         this.outputPos = this.writePos;
         System.arraycopy(var2, var2.length - this.writePos, this.buffer, 0, this.writePos);
      }
   }

   public final int getByteAtDistance(int var1) {
      int var2 = this.writePos - var1 - 1;
      if (var1 >= this.writePos) {
         var2 += this.capacity;
      }

      return this.buffer[var2] & 0xFF;
   }

   public final void copyMatch(int var1, int var2) throws IOException {
      if (var1 >= 0 && var1 < this.maxWritePos) {
         int var3 = Math.min(this.copyLimit - this.writePos, var2);
         this.pendingLength = var2 - var3;
         this.pendingDistance = var1;
         if ((var2 = this.writePos - var1 - 1) < 0) {
            assert this.maxWritePos == this.capacity;
            var2 += this.capacity;
            int var4 = Math.min(this.capacity - var2, var3);
            assert var4 <= var1 + 1;
            System.arraycopy(this.buffer, var2, this.buffer, this.writePos, var4);
            this.writePos += var4;
            var2 = 0;
            if ((var3 -= var4) == 0) {
               return;
            }
         }

         assert var2 < this.writePos;
         assert var3 > 0;

         int var7;
         do {
            var7 = Math.min(var3, this.writePos - var2);
            System.arraycopy(this.buffer, var2, this.buffer, this.writePos, var7);
            this.writePos += var7;
         } while ((var3 -= var7) > 0);

         if (this.maxWritePos < this.writePos) {
            this.maxWritePos = this.writePos;
         }
      } else {
         throw new IOException();
      }
   }
}
