package org.example.edgefabric.Service.ConsistentHashService;

import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class ConsistentHash<T> {

    private final int numberOfVirtualNodes;
    private final SortedMap<Integer, T> ring = new TreeMap<>();


    public ConsistentHash(int numberOfVirtualNodes, Collection<T> nodes) {
        this.numberOfVirtualNodes = numberOfVirtualNodes;
        for (T node : nodes) {
            addNode(node);
        }
    }

    private int hash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));
            return ((digest[3] & 0xFF) << 24)
                    | ((digest[2] & 0xFF) << 16)
                    | ((digest[1] & 0xFF) << 8)
                    | (digest[0] & 0xFF);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void addNode(T node) {
        for (int i = 0; i < numberOfVirtualNodes; i++) {
            ring.put(hash(node.toString() + "#" + i), node);
        }
    }

    public void removeNode(T node) {
        for (int i = 0; i < numberOfVirtualNodes; i++) {
            ring.remove(hash(node.toString() + "#" + i));
        }
    }

    public T getNode(String key) {
        if (ring.isEmpty()) {
            return null;
        }
        int hash = hash(key);
        if (!ring.containsKey(hash)) {
            SortedMap<Integer, T> tailMap = ring.tailMap(hash);
            hash = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        }
        return ring.get(hash);
    }
}