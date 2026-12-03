package com.myspace.payment_gateway.commonlib.cache;

import java.util.Optional;

public interface CustomCache<K, V> {
    Optional<V> get(K id);
    void put(K id, V entry);
    void evict(K id);
}
