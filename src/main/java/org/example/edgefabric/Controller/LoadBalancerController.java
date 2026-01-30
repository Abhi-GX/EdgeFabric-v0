package org.example.edgefabric.Controller;

import org.example.edgefabric.Service.ConsistentHashService.ConsistentHash;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/cache")
public class LoadBalancerController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ConsistentHash<String> hashRing;

    public LoadBalancerController() {
        // List of physical nodes
        List<String> nodes = Arrays.asList(
                "http://localhost:8081",
                "http://localhost:8082",
                "http://localhost:8083"
        );
        this.hashRing = new ConsistentHash<>(3, nodes); // 3 virtual nodes per physical node
    }

    @GetMapping("/{key}")
    public String get(@PathVariable String key) {
        String node = hashRing.getNode(key);
        System.out.println("[LB] GET key=" + key + " -> " + node); // print mapping
        return restTemplate.getForObject(node + "/cache/" + key, String.class);
    }

    @PutMapping("/{key}")
    public String put(@PathVariable String key, @RequestParam String value) {
        String node = hashRing.getNode(key);
        System.out.println("[LB] PUT key=" + key + ", value=" + value + " -> " + node);

        String url = node + "/cache/" + key + "?value=" + value;
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                HttpEntity.EMPTY,
                String.class
        );
        return response.getBody();
    }

    @DeleteMapping("/{key}")
    public String delete(@PathVariable String key) {
        String node = hashRing.getNode(key);
        System.out.println("[LB] DELETE key=" + key + " -> " + node);
        restTemplate.delete(node + "/cache/" + key);
        return "Deleted from " + node;
    }
}