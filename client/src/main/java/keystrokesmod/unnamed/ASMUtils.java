package keystrokesmod.unnamed;

import java.lang.reflect.Field;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class ASMUtils {
   public static boolean matchesOpcodes(AbstractInsnNode var0, int... var1) {
      try {
         for (int var2 = 0; var2 < var1.length; var2++) {
            if (var0.getOpcode() != var1[var2]) {
               return false;
            }

            if ((var0 = var0.getNext()) == null) {
               return var2 == var1.length - 1;
            }
         }

         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static void removeInstructions(InsnList var0, AbstractInsnNode var1, int var2) {
      for (int var3 = 0; var3 < var2; var3++) {
         AbstractInsnNode var4 = var1.getNext();
         var0.remove(var1);
         if (var4 == null) {
            break;
         }

         var1 = var4;
      }
   }

   public static String getOpcodeName(int var0) {
      Field[] var1 = Opcodes.class.getFields();

      for (Field var5 : var1) {
         try {
            int var6 = var5.getInt(null);
            if (var6 == var0) {
               return var5.getName();
            }
         } catch (Exception var7) {
         }
      }

      return "unknown";
   }

   public static String dotsToSlashes(String var0) {
      return var0.replace(".", "/");
   }

   public static boolean matchesPreviousOpcodes(AbstractInsnNode var0, int... var1) {
      try {
         for (int var2 = var1.length - 1; var2 >= 0; var2--) {
            if (var0.getOpcode() != var1[var2]) {
               return false;
            }

            if ((var0 = var0.getPrevious()) == null) {
               return false;
            }
         }

         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static void printInstruction(AbstractInsnNode var0) {
      int var1 = var0.getOpcode();
      String var2 = var1 + new String(new char[4 - String.valueOf(var1).length()]).replace("\u0000", " ") + var0.getClass().getSimpleName();
      if (!(var0 instanceof VarInsnNode)) {
         if (!(var0 instanceof MethodInsnNode)) {
            if (var0 instanceof InsnNode) {
               var2 = var2 + " " + getOpcodeName(var1);
            }
         } else {
            MethodInsnNode var3 = (MethodInsnNode)var0;
            var2 = var2 + " " + getOpcodeName(var1) + " " + var3.name;
         }
      } else {
         VarInsnNode var4 = (VarInsnNode)var0;
         var2 = var2 + " " + getOpcodeName(var1) + " " + var4.var;
      }

      System.out.println(var2);
   }
}
