package com.corpaliv.usuarioservice;

import com.corpaliv.usuarioservice.exception.CredencialesInvalidasException;
import com.corpaliv.usuarioservice.exception.DatosInvalidosException;
import com.corpaliv.usuarioservice.model.TokenRecuperacion;
import com.corpaliv.usuarioservice.repository.TokenRecuperacionRepository;
import com.corpaliv.usuarioservice.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:corpaliv_usuario_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"app.jwt.secret=test-only-corpaliv-key-not-for-production-32bytes"
})
class UsuarioServiceApplicationTests {
	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private TokenRecuperacionRepository tokenRecuperacionRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void columnaRolSePersisteComoTextoParaPermitirMigraciones() {
		String tipo = jdbcTemplate.queryForObject(
				"SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'USUARIOS' AND COLUMN_NAME = 'ROL'",
				String.class);
		assertTrue(tipo.toLowerCase().contains("character") || tipo.toLowerCase().contains("varchar"));
	}

	@Test
	void intentosFallidosSePersistenYElQuintoConsumeToken() {
		TokenRecuperacion token = new TokenRecuperacion();
		token.setUsuarioId(42L);
		token.setCorreo("intentos@example.test");
		token.setCodigoHash(passwordEncoder.encode("123456"));
		token.setExpiraEn(LocalDateTime.now().plusMinutes(5));
		token.setUsado(false);
		token.setIntentosFallidos(0);
		token = tokenRecuperacionRepository.saveAndFlush(token);

		Long tokenId = token.getId();
		for (int intento = 1; intento <= 5; intento++) {
			assertThrows(CredencialesInvalidasException.class,
					() -> usuarioService.confirmarRecuperacion("intentos@example.test", "000000", "NuevaClave123"));
			TokenRecuperacion persistido = tokenRecuperacionRepository.findById(tokenId).orElseThrow();
			assertEquals(intento, persistido.getIntentosFallidos());
			assertEquals(intento == 5, persistido.isUsado());
		}
	}

	@Test
	void codigoExpiradoQuedaConsumidoEnBaseDeDatos() {
		TokenRecuperacion token = new TokenRecuperacion();
		token.setUsuarioId(43L);
		token.setCorreo("expirado@example.test");
		token.setCodigoHash(passwordEncoder.encode("123456"));
		token.setExpiraEn(LocalDateTime.now().minusMinutes(1));
		token.setUsado(false);
		token.setIntentosFallidos(0);
		token = tokenRecuperacionRepository.saveAndFlush(token);
		Long tokenId = token.getId();

		assertThrows(DatosInvalidosException.class,
				() -> usuarioService.confirmarRecuperacion("expirado@example.test", "123456", "NuevaClave123"));
		assertTrue(tokenRecuperacionRepository.findById(tokenId).orElseThrow().isUsado());
	}

}
