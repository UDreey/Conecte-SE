package br.com.conectse.projeto_conecte.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.dto.catalog.CatalogItemResponse;
import br.com.conectse.projeto_conecte.dto.catalog.CityResponse;
import br.com.conectse.projeto_conecte.repository.AreaRepository;
import br.com.conectse.projeto_conecte.repository.CityRepository;
import br.com.conectse.projeto_conecte.repository.GoalRepository;
import br.com.conectse.projeto_conecte.repository.SkillRepository;

@Service
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

	private final AreaRepository areaRepository;
	private final SkillRepository skillRepository;
	private final GoalRepository goalRepository;
	private final CityRepository cityRepository;

	public CatalogServiceImpl(
			AreaRepository areaRepository,
			SkillRepository skillRepository,
			GoalRepository goalRepository,
			CityRepository cityRepository) {
		this.areaRepository = areaRepository;
		this.skillRepository = skillRepository;
		this.goalRepository = goalRepository;
		this.cityRepository = cityRepository;
	}

	@Override
	public List<CatalogItemResponse> areas() {
		return areaRepository.findAllByOrderByName().stream()
				.map(area -> new CatalogItemResponse(area.getId(), area.getName()))
				.toList();
	}

	@Override
	public List<CatalogItemResponse> skills(String query) {
		var skills = query == null || query.isBlank()
				? skillRepository.findAllByOrderByName()
				: skillRepository.findAllByNameContainingIgnoreCaseOrderByName(query.trim());
		return skills.stream()
				.map(skill -> new CatalogItemResponse(skill.getId(), skill.getName()))
				.toList();
	}

	@Override
	public List<CatalogItemResponse> goals() {
		return goalRepository.findAllByOrderByName().stream()
				.map(goal -> new CatalogItemResponse(goal.getId(), goal.getName()))
				.toList();
	}

	@Override
	public List<CityResponse> cities(String query) {
		var cities = query == null || query.isBlank()
				? cityRepository.findAllByOrderByName()
				: cityRepository.findByNameContainingIgnoreCaseOrderByName(query.trim());
		return cities.stream()
				.map(city -> new CityResponse(
						city.getId(), city.getName(), city.getState().getCode(), city.getState().getName()))
				.toList();
	}
}
