package br.com.conectse.projeto_conecte.service;

import java.util.List;

import br.com.conectse.projeto_conecte.dto.catalog.CatalogItemResponse;
import br.com.conectse.projeto_conecte.dto.catalog.CityResponse;

public interface CatalogService {

	List<CatalogItemResponse> areas();

	List<CatalogItemResponse> skills(String query);

	List<CatalogItemResponse> goals();

	List<CityResponse> cities(String query);
}
