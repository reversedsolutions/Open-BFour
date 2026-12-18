import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface PsapiLibrary extends StdCallLibrary {
   PsapiLibrary instance = (PsapiLibrary)Native.loadLibrary("Psapi", PsapiLibrary.class);

   int GetModuleFileNameExA(HANDLE var1, Pointer var2, byte[] var3, int var4);

   boolean EnumProcessModules(HANDLE var1, Pointer[] var2, int var3, IntByReference var4);
}
