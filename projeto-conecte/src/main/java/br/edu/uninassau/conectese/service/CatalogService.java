package br.edu.uninassau.conectese.service;

import java.util.List;

import br.edu.uninassau.conectese.dto.catalog.CatalogItemResponse;
import br.edu.uninassau.conectese.dto.catalog.CityResponse;

public interface CatalogService {

	List<CatalogItemResponse> areas();

	List<CatalogItemResponse> skills(String query);

	List<CatalogItemResponse> goals();

	List<CityResponse> cities(String query);
}
