package co.edu.clase.microservicio_plazoleta.infraestructura.entrada.seguridad;

import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ListarRestaurantesPropietarioHandler;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.infraestructura.entrada.rest.seguridad.TokenJwtServicio;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.EstadoToken;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.PerfilUsuario;

// import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

// import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({
        "desarrollo",
        "prueba"
})
class ListarRestaurantesPropietarioSeguridadTest {

    private static final String TOKEN =
            "token-prueba-ext02";

    private static final Long PROPIETARIO_ID =
            12L;

    private static final String RUTA_PROPIETARIO =
            "/api/v1/restaurantes/mis-restaurantes";

    private static final String RUTA_ADMINISTRADOR =
            "/api/v1/restaurantes/propietario/12";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TokenJwtServicio tokenJwtServicio;

    @MockitoBean
    private ListarRestaurantesPropietarioHandler
            listarRestaurantesPropietarioHandler;

    // @BeforeEach
    // void prepararRespuesta() {

    //     Pagina<?> pagina = new Pagina<>(
    //             List.of(),
    //             0,
    //             10,
    //             0,
    //             0,
    //             true,
    //             true
    //     );

    //     /*
    //      * El handler se configura individualmente
    //      * en las pruebas que requieren una respuesta.
    //      */
    // }

    @Test
    void propietarioPuedeConsultarSusRestaurantes()
            throws Exception {

        configurarToken(
                PerfilUsuario.PROPIETARIO
        );

        configurarPaginaVacia();

        mockMvc.perform(
                        get(RUTA_PROPIETARIO)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + TOKEN
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.contenido.length()")
                                .value(0)
                );

        verify(
                listarRestaurantesPropietarioHandler
        ).ejecutar(
                PROPIETARIO_ID,
                0,
                10
        );
    }

    @Test
    void administradorPuedeConsultarRestaurantesDePropietario()
            throws Exception {

        configurarToken(
                PerfilUsuario.ADMINISTRADOR
        );

        configurarPaginaVacia();

        mockMvc.perform(
                        get(RUTA_ADMINISTRADOR)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + TOKEN
                                )
                )
                .andExpect(status().isOk());

        verify(
                listarRestaurantesPropietarioHandler
        ).ejecutar(
                PROPIETARIO_ID,
                0,
                10
        );
    }

    @Test
    void administradorNoPuedeConsultarMisRestaurantes()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.ADMINISTRADOR,
                RUTA_PROPIETARIO
        );
    }

    @Test
    void propietarioNoPuedeConsultarOtroPropietario()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.PROPIETARIO,
                RUTA_ADMINISTRADOR
        );
    }

    @Test
    void empleadoNoPuedeConsultarMisRestaurantes()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.EMPLEADO,
                RUTA_PROPIETARIO
        );
    }

    @Test
    void empleadoNoPuedeConsultarRestaurantesDePropietario()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.EMPLEADO,
                RUTA_ADMINISTRADOR
        );
    }

    @Test
    void clienteNoPuedeConsultarMisRestaurantes()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.CLIENTE,
                RUTA_PROPIETARIO
        );
    }

    @Test
    void clienteNoPuedeConsultarRestaurantesDePropietario()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.CLIENTE,
                RUTA_ADMINISTRADOR
        );
    }

    @Test
    void debeRechazarMisRestaurantesSinToken()
            throws Exception {

        mockMvc.perform(
                        get(RUTA_PROPIETARIO)
                )
                .andExpect(
                        status().isUnauthorized()
                );

        verificarHandlerNoInvocado();
    }

    @Test
    void debeRechazarConsultaAdministradorSinToken()
            throws Exception {

        mockMvc.perform(
                        get(RUTA_ADMINISTRADOR)
                )
                .andExpect(
                        status().isUnauthorized()
                );

        verificarHandlerNoInvocado();
    }

    private void configurarToken(
            PerfilUsuario perfil) {

        when(tokenJwtServicio.validar(TOKEN))
                .thenReturn(
                        EstadoToken.VALIDO
                );

        when(tokenJwtServicio.extraerPerfil(TOKEN))
                .thenReturn(perfil);

        when(tokenJwtServicio.extraerUsuarioId(TOKEN))
                .thenReturn(PROPIETARIO_ID);

        when(tokenJwtServicio.extraerCorreo(TOKEN))
                .thenReturn(
                        "usuario@prueba.com"
                );
    }

    private void configurarPaginaVacia() {

        when(
                listarRestaurantesPropietarioHandler
                        .ejecutar(
                                PROPIETARIO_ID,
                                0,
                                10
                        )
        ).thenReturn(
                new Pagina<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true,
                        true
                )
        );
    }

    private void verificarAccesoDenegado(
            PerfilUsuario perfil,
            String ruta)
            throws Exception {

        configurarToken(perfil);

        mockMvc.perform(
                        get(ruta)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + TOKEN
                                )
                )
                .andExpect(
                        status().isForbidden()
                );

        verificarHandlerNoInvocado();
    }

    private void verificarHandlerNoInvocado() {

        verify(
                listarRestaurantesPropietarioHandler,
                never()
        ).ejecutar(
                anyLong(),
                anyInt(),
                anyInt()
        );
    }
}
