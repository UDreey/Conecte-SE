package br.edu.uninassau.conectese.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import br.edu.uninassau.conectese.dto.catalog.CatalogItemResponse;
import br.edu.uninassau.conectese.dto.catalog.CityResponse;
import br.edu.uninassau.conectese.service.CatalogService;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {

	private final CatalogService catalogService;

	public CatalogController(CatalogService catalogService) {
		this.catalogService = catalogService;
	}

	@GetMapping("/areas")
	public List<CatalogItemResponse> areas() {
		return catalogService.areas();
	}

	@GetMapping("/skills")
	public List<CatalogItemResponse> skills(@RequestParam(required = false) String q) {
		return catalogService.skills(q);
	}

	@GetMapping("/goals")
	public List<CatalogItemResponse> goals() {
		return catalogService.goals();
	}

	@GetMapping("/cities")
	public List<CityResponse> cities(@RequestParam(required = false) String q) {
		return catalogService.cities(q);
	}
}
