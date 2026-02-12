package com.example.demo;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Service
public class RoutingService {

	private Map<String, Country> countryMap = new HashMap<>();

	@PostConstruct
	public void init() throws Exception {
	    ObjectMapper mapper = new ObjectMapper();
	    
	    ClassPathResource resource = new ClassPathResource("data/countries.json");

	    try (InputStream inputStream = resource.getInputStream()) {
	        List<Country> countries = mapper.readValue(inputStream, new TypeReference<>() {});
	        for (Country c : countries) {
	            countryMap.put(c.getCca3(), c);
	        }
	    }
	}

	public List<String> getRoute(String origin, String destination) {
		origin = origin.toUpperCase();
		destination = destination.toUpperCase();

		if (!countryMap.containsKey(origin) || !countryMap.containsKey(destination)) {
			return null;
		}

		Queue<List<String>> queue = new LinkedList<>();
		Set<String> visited = new HashSet<>();
		queue.add(List.of(origin));
		visited.add(origin);

		while (!queue.isEmpty()) {
			List<String> path = queue.poll();
			String last = path.get(path.size() - 1);

			if (last.equals(destination)) {
				return path;
			}

			Country country = countryMap.get(last);
			if (country.getBorders() != null) {
				for (String neighbor : country.getBorders()) {
					if (!visited.contains(neighbor)) {
						visited.add(neighbor);
						List<String> newPath = new ArrayList<>(path);
						newPath.add(neighbor);
						queue.add(newPath);
					}
				}
			}
		}

		return null;
	}
}