package dev.jnic.adwSZn;

final class LiteralModel extends BitModel {
   final LiteralModelSet modelSet;

   private LiteralModel(LiteralModelSet var1) {
      this.modelSet = var1;
   }

   LiteralModel(LiteralModelSet var1, byte var2) {
      this(var1);
   }
}
