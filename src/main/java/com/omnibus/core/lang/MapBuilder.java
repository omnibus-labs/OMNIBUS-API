package com.omnibus.core.lang;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class MapBuilder<K, V> {
    private final Map<K, V> map;
    private MapBuilder(Supplier<Map<K, V>> supplier){this.map = supplier.get();}
    public final static <K, V> MapBuilder<K, V> hash(){return new MapBuilder<K, V>(HashMap::new);}
    public final static <K, V> MapBuilder<K, V> hash(Supplier<Map<K,V>> supplier){return new MapBuilder<>(supplier);}
    public final MapBuilder<K, V> p(K key, V value){this.map.put(key, value); return this;} 
    public final Map<K, V> build(){return this.map;};
}
