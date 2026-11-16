package br.edu.uninassau.conectese;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import io.swagger.v3.oas.models.OpenAPI;
import br.edu.uninassau.conectese.repository.AreaRepository;
import br.edu.uninassau.conectese.repository.AiInteractionRepository;
import br.edu.uninassau.conectese.repository.CityRepository;
import br.edu.uninassau.conectese.repository.ConnectionRepository;
import br.edu.uninassau.conectese.repository.ConversationRepository;
import br.edu.uninassau.conectese.repository.ExperienceRepository;
import br.edu.uninassau.conectese.repository.FavoriteRepository;
import br.edu.uninassau.conectese.repository.GoalRepository;
import br.edu.uninassau.conectese.repository.MessageRepository;
import br.edu.uninassau.conectese.repository.RefreshTokenRepository;
import br.edu.uninassau.conectese.repository.SkillRepository;
import br.edu.uninassau.conectese.repository.UserProfileRepository;
import br.edu.uninassau.conectese.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ConecteSeApplicationTests {

	@Autowired
	private OpenAPI openAPI;

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserRepository userRepository;

	@MockBean
	private UserProfileRepository userProfileRepository;

	@MockBean
	private AreaRepository areaRepository;

	@MockBean
	private CityRepository cityRepository;

	@MockBean
	private SkillRepository skillRepository;

	@MockBean
	private GoalRepository goalRepository;

	@MockBean
	private RefreshTokenRepository refreshTokenRepository;

	@MockBean
	private ConnectionRepository connectionRepository;

	@MockBean
	private FavoriteRepository favoriteRepository;

	@MockBean
	private ExperienceRepository experienceRepository;

	@MockBean
	private ConversationRepository conversationRepository;

	@MockBean
	private MessageRepository messageRepository;

	@MockBean
	private AiInteractionRepository aiInteractionRepository;

	@Test
	void contextLoads() {
		assertThat(openAPI.getInfo().getTitle()).isEqualTo("Conecte-SE 50+ API");
	}

	@Test
	void publicCatalogEndpointIsAvailableWithoutAuthentication() throws Exception {
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
						.get("/api/v1/catalog/areas"))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$").isArray());
	}

	@Test
	void privateProfileEndpointReturnsStandardUnauthorizedResponse() throws Exception {
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/me"))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isUnauthorized())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.status").value(401))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code").value("UNAUTHORIZED"));
	}

}
