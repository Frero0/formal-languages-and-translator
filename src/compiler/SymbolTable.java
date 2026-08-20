import java.util.HashMap;
import java.util.Map;

public final class SymbolTable {
  private final Map<String, Integer> addresses = new HashMap<String, Integer>();

  public void insert(String name, int address) {
    if (addresses.containsKey(name)) {
      throw new IllegalArgumentException("Variable already exists: " + name);
    }
    if (addresses.containsValue(address)) {
      throw new IllegalArgumentException("Memory address already in use: " + address);
    }
    addresses.put(name, address);
  }

  public int lookupAddress(String name) {
    return addresses.getOrDefault(name, -1);
  }
}
