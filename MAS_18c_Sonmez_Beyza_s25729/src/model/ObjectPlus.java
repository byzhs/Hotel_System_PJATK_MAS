package model;

import java.io.*;
import java.util.*;

public class ObjectPlus implements Serializable {
    private static Map<Class<?>, List<ObjectPlus>> extents = new HashMap<>();

    protected ObjectPlus() {
        Class<?> cls = this.getClass();
        synchronized (ObjectPlus.class) {
            extents.computeIfAbsent(cls, k -> new ArrayList<>()).add(this);
        }
    }

    public static synchronized <T extends ObjectPlus> List<T> getExtent(Class<T> cls) {
        List<ObjectPlus> list = extents.get(cls);
        if (list == null) return Collections.emptyList();
        return (List<T>) Collections.unmodifiableList(list);
    }

    public static synchronized void removeFromExtent(ObjectPlus obj) {
        List<ObjectPlus> list = extents.get(obj.getClass());
        if (list != null) list.remove(obj);
    }

    public static synchronized void clearAll() {
        extents.clear();
    }

    public static synchronized void saveAll(String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(extents);
        }
    }

    public static synchronized void loadAll(String filePath) throws IOException, ClassNotFoundException {
        File f = new File(filePath);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            extents = (Map<Class<?>, List<ObjectPlus>>) ois.readObject();
        }
    }
}
