package dev.jnic.adwSZn;

final class LiteralModelSet extends ModelIndex {
   final LiteralModel[] models;
   final LzmaDecoder decoder;

   LiteralModelSet(LzmaDecoder var1, int var2, int var3) {
      super(var2, var3);
      this.decoder = var1;
      this.models = new LiteralModel[1 << var2 + var3];

      for (int var4 = 0; var4 < this.models.length; var4++) {
         this.models[var4] = new LiteralModel(this, (byte)0);
      }
   }

   final void reset() {
      for (int var1 = 0; var1 < this.models.length; var1++) {
         this.models[var1].reset();
      }
   }
}
