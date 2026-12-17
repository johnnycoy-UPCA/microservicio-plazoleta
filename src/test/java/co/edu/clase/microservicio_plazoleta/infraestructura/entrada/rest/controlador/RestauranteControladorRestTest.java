package co.edu.clase.microservicio_plazoleta.infraestructura.entrada.rest.controlador;

import co.edu.clase.microservicio_plazoleta.aplicacion.dto.respuesta.RestauranteRespuestaDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.dto.solicitud.CrearRestauranteSolicitudDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.CrearRestauranteHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ListarPlatosHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ListarRestaurantesHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ListarRestaurantesPropietarioHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ValidarRestaurantePropietarioHandler;
import co.edu.clase.microservicio_plazoleta.dominio.excepcion.ExcepcionPlazoleta;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.infraestructura.entrada.rest.manejador.ManejadorGlobalExcepciones;
import co.edu.clase.microservicio_plazoleta.util.constantes.CodigosError;
import co.edu.clase.microservicio_plazoleta.util.constantes.ConstantesApi;
import co.edu.clase.microservicio_plazoleta.util.constantes.MensajesError;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.CategoriaError;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestauranteControladorRestTest {

    @Mock
    private CrearRestauranteHandler crearRestauranteHandler;
    @Mock
	private ListarRestaurantesHandler listarRestaurantesHandler;
	@Mock
	private ListarPlatosHandler listarPlatosHandler;
	@Mock
	private ValidarRestaurantePropietarioHandler validarRestaurantePropietarioHandler;
	@Mock
	private ListarRestaurantesPropietarioHandler listarRestaurantesPropietarioHandler;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void configurar() {
        RestauranteControladorRest controlador =
                new RestauranteControladorRest(
                        crearRestauranteHandler,
						listarRestaurantesHandler,
						listarPlatosHandler,
						validarRestaurantePropietarioHandler,
						listarRestaurantesPropietarioHandler
                );

        LocalValidatorFactoryBean validador =
                new LocalValidatorFactoryBean();

        validador.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controlador)
                .setControllerAdvice(
                        new ManejadorGlobalExcepciones()
                )
                .setValidator(validador)
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    void debeCrearRestauranteYResponderCreado()
            throws Exception {

        CrearRestauranteSolicitudDto solicitud =
                crearSolicitudValida();

        when(crearRestauranteHandler.ejecutar(
                any(CrearRestauranteSolicitudDto.class)
        )).thenReturn(crearRespuesta());

        mockMvc.perform(post(
                        ConstantesApi.API_RESTAURANTES
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                solicitud
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Restaurante Caribe"))
                .andExpect(jsonPath("$.nit")
                        .value("900123456"))
                .andExpect(jsonPath("$.activo")
                        .value(true));

        verify(crearRestauranteHandler)
                .ejecutar(any(
                        CrearRestauranteSolicitudDto.class
                ));
    }

    @Test
    void debeRechazarNitConFormatoInvalido()
            throws Exception {

        CrearRestauranteSolicitudDto solicitud =
                crearSolicitudValida();

        solicitud.setNit("900ABC");

        mockMvc.perform(post(
                        ConstantesApi.API_RESTAURANTES
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                solicitud
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("VAL-001"))
                .andExpect(jsonPath("$.detalles.nit")
                        .exists());
    }

    private CrearRestauranteSolicitudDto
            crearSolicitudValida() {

        CrearRestauranteSolicitudDto solicitud =
                new CrearRestauranteSolicitudDto();

        solicitud.setNombre("Restaurante Caribe");
        solicitud.setNit("900123456");
        solicitud.setDireccion("Calle 72 # 45-10");
        solicitud.setCelular("+573001234567");
        solicitud.setUrlLogo(
                "https://ejemplo.com/logo.png"
        );
        solicitud.setPropietarioId(2L);

        return solicitud;
    }

    private RestauranteRespuestaDto crearRespuesta() {
        RestauranteRespuestaDto respuesta =
                new RestauranteRespuestaDto();

        respuesta.setId(1L);
        respuesta.setNombre("Restaurante Caribe");
        respuesta.setNit("900123456");
        respuesta.setDireccion("Calle 72 # 45-10");
        respuesta.setCelular("+573001234567");
        respuesta.setUrlLogo(
                "https://ejemplo.com/logo.png"
        );
        respuesta.setPropietarioId(2L);
        respuesta.setActivo(Boolean.TRUE);
        respuesta.setFechaCreacion(
                LocalDateTime.of(
                        2026, 11, 15, 10, 0
                )
        );

        return respuesta;
    }

	@Test
	void debeListarRestaurantesDePropietario()
			throws Exception {

		RestauranteRespuestaDto restaurante =
				crearRespuesta();

		Pagina<RestauranteRespuestaDto> pagina =
				new Pagina<>(
						List.of(restaurante),
						0,
						10,
						1,
						1,
						true,
						true
				);

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(2L, 0, 10)
		).thenReturn(pagina);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/2"
						)
								.param("pagina", "0")
								.param("tamano", "10")
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.contenido.length()")
								.value(1)
				)
				.andExpect(
						jsonPath("$.contenido[0].id")
								.value(1)
				)
				.andExpect(
						jsonPath("$.contenido[0].nombre")
								.value("Restaurante Caribe")
				)
				.andExpect(
						jsonPath("$.contenido[0].propietarioId")
								.value(2)
				)
				.andExpect(
						jsonPath("$.contenido[0].activo")
								.value(true)
				)
				.andExpect(
						jsonPath("$.paginaActual")
								.value(0)
				)
				.andExpect(
						jsonPath("$.tamanoPagina")
								.value(10)
				)
				.andExpect(
						jsonPath("$.totalElementos")
								.value(1)
				)
				.andExpect(
						jsonPath("$.totalPaginas")
								.value(1)
				);

		verify(
				listarRestaurantesPropietarioHandler
		).ejecutar(2L, 0, 10);
	}

	@Test
	void debeDevolverPaginaVaciaParaPropietarioSinRestaurantes()
			throws Exception {

		Pagina<RestauranteRespuestaDto> pagina =
				new Pagina<>(
						List.of(),
						0,
						10,
						0,
						0,
						true,
						true
				);

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(2L, 0, 10)
		).thenReturn(pagina);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/2"
						)
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.contenido.length()")
								.value(0)
				)
				.andExpect(
						jsonPath("$.totalElementos")
								.value(0)
				)
				.andExpect(
						jsonPath("$.totalPaginas")
								.value(0)
				);

		verify(
				listarRestaurantesPropietarioHandler
		).ejecutar(2L, 0, 10);
	}

	@Test
	void debeRecibirPaginacionPersonalizada()
			throws Exception {

		Pagina<RestauranteRespuestaDto> pagina =
				new Pagina<>(
						List.of(),
						2,
						5,
						0,
						0,
						false,
						true
				);

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(2L, 2, 5)
		).thenReturn(pagina);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/2"
						)
								.param("pagina", "2")
								.param("tamano", "5")
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.paginaActual")
								.value(2)
				)
				.andExpect(
						jsonPath("$.tamanoPagina")
								.value(5)
				);

		verify(
				listarRestaurantesPropietarioHandler
		).ejecutar(2L, 2, 5);
	}

	@Test
	void debeRechazarPaginaNegativa()
			throws Exception {

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(2L, -1, 10)
		).thenThrow(
				new ExcepcionPlazoleta(
						CodigosError.PAGINA_INVALIDA,
						MensajesError.PAGINA_INVALIDA,
						CategoriaError.VALIDACION
				)
		);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/2"
						)
								.param("pagina", "-1")
				)
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.codigo")
								.value(
										CodigosError.PAGINA_INVALIDA
								)
				)
				.andExpect(
						jsonPath("$.estado")
								.value(400)
				);
	}

	@Test
	void debeRechazarTamanoInvalido()
			throws Exception {

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(2L, 0, 101)
		).thenThrow(
				new ExcepcionPlazoleta(
						CodigosError.TAMANO_PAGINA_INVALIDO,
						MensajesError.TAMANO_PAGINA_INVALIDO,
						CategoriaError.VALIDACION
				)
		);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/2"
						)
								.param("tamano", "101")
				)
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.codigo")
								.value(
										CodigosError
												.TAMANO_PAGINA_INVALIDO
								)
				);
	}

	@Test
	void debeRechazarPropietarioInvalido()
			throws Exception {

		when(
				listarRestaurantesPropietarioHandler
						.ejecutar(0L, 0, 10)
		).thenThrow(
				new ExcepcionPlazoleta(
						CodigosError.SOLICITUD_INVALIDA,
						MensajesError.SOLICITUD_INVALIDA,
						CategoriaError.VALIDACION
				)
		);

		mockMvc.perform(
						get(
								ConstantesApi.API_RESTAURANTES
										+ "/propietario/0"
						)
				)
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.codigo")
								.value(
										CodigosError.SOLICITUD_INVALIDA
								)
				);
	}
}