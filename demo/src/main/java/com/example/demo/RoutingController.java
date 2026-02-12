package com.example.demo;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/routing")
public class RoutingController {

	private final RoutingService routingService;

	public RoutingController(RoutingService routingService) {
		this.routingService = routingService;
	}

	@GetMapping("/{origin}/{destination}")
	public ResponseEntity<?> getRoute(@PathVariable String origin,
			@PathVariable String destination) {
		List<String> route = routingService.getRoute(origin, destination);

		if (route == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("error", "No land route found"));
		}

		return ResponseEntity.ok(Map.of("route", route));
	}
}