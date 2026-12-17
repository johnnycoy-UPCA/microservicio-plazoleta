package co.edu.clase.microservicio_plazoleta.dominio.casouso;

import co.edu.clase.microservicio_plazoleta.dominio.excepcion.ExcepcionPlazoleta;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Restaurante;
import co.edu.clase.microservicio_plazoleta.dominio.spi.RestaurantePersistenciaPuerto;
import co.edu.clase.microservicio_plazoleta.util.constantes.CodigosError;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListarRestaurantesPropietarioCasoUsoTest {

    private static final Long PROPIETARIO_ID = 12L;

    @Mock
    private RestaurantePersistenciaPuerto
            restaurantePersistenciaPuerto;

    private ListarRestaurantesPropietarioCasoUso casoUso;

    @BeforeEach
    void configurar() {
        casoUso =
                new ListarRestaurantesPropietarioCasoUso(
                        restaurantePersistenciaPuerto
                );
    }

    @Test
    void debeListarRestaurantesDelPropietario() {

        Restaurante primero = crearRestaurante(
                1L,
                true
        );

        Restaurante segundo = crearRestaurante(
                2L,
                false
        );

        Pagina<Restaurante> pagina =
                new Pagina<>(
                        List.of(primero, segundo),
                        0,
                        10,
                        2,
                        1,
                        true,
                        true
                );

        when(restaurantePersistenciaPuerto
                .listarPorPropietario(
                        PROPIETARIO_ID,
                        0,
                        10
                ))
                .thenReturn(pagina);

        Pagina<Restaurante> resultado =
                casoUso.listar(
                        PROPIETARIO_ID,
                        0,
                        10
                );

        assertEquals(
                2,
                resultado.getContenido().size()
        );

        assertEquals(
                2,
                resultado.getTotalElementos()
        );

        assertTrue(
                resultado.getContenido()
                        .get(0)
                        .getActivo()
        );

        assertFalse(
                resultado.getContenido()
                        .get(1)
                        .getActivo()
        );

        verify(restaurantePersistenciaPuerto)
                .listarPorPropietario(
                        PROPIETARIO_ID,
                        0,
                        10
                );
    }

    @Test
    void debeDevolverPaginaVacia() {

        Pagina<Restaurante> pagina =
                new Pagina<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true,
                        true
                );

        when(restaurantePersistenciaPuerto
                .listarPorPropietario(
                        PROPIETARIO_ID,
                        0,
                        10
                ))
                .thenReturn(pagina);

        Pagina<Restaurante> resultado =
                casoUso.listar(
                        PROPIETARIO_ID,
                        0,
                        10
                );

        assertTrue(
                resultado.getContenido().isEmpty()
        );

        assertEquals(
                0,
                resultado.getTotalElementos()
        );
    }

    @Test
    void debeRechazarPropietarioNulo() {

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.listar(
                                null,
                                0,
                                10
                        )
                );

        assertEquals(
                CodigosError.SOLICITUD_INVALIDA,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                restaurantePersistenciaPuerto
        );
    }

    @Test
    void debeRechazarPropietarioNoPositivo() {

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.listar(
                                0L,
                                0,
                                10
                        )
                );

        assertEquals(
                CodigosError.SOLICITUD_INVALIDA,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                restaurantePersistenciaPuerto
        );
    }

    @Test
    void debeRechazarPaginaNegativa() {

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.listar(
                                PROPIETARIO_ID,
                                -1,
                                10
                        )
                );

        assertEquals(
                CodigosError.PAGINA_INVALIDA,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                restaurantePersistenciaPuerto
        );
    }

    @Test
    void debeRechazarTamanoCero() {

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.listar(
                                PROPIETARIO_ID,
                                0,
                                0
                        )
                );

        assertEquals(
                CodigosError.TAMANO_PAGINA_INVALIDO,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                restaurantePersistenciaPuerto
        );
    }

    @Test
    void debeRechazarTamanoMayorACien() {

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.listar(
                                PROPIETARIO_ID,
                                0,
                                101
                        )
                );

        assertEquals(
                CodigosError.TAMANO_PAGINA_INVALIDO,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                restaurantePersistenciaPuerto
        );
    }

    @Test
    void debeAceptarTamanoMaximo() {

        Pagina<Restaurante> pagina =
                new Pagina<>(
                        List.of(),
                        0,
                        100,
                        0,
                        0,
                        true,
                        true
                );

        when(restaurantePersistenciaPuerto
                .listarPorPropietario(
                        PROPIETARIO_ID,
                        0,
                        100
                ))
                .thenReturn(pagina);

        Pagina<Restaurante> resultado =
                casoUso.listar(
                        PROPIETARIO_ID,
                        0,
                        100
                );

        assertEquals(
                100,
                resultado.getTamanoPagina()
        );

        verify(restaurantePersistenciaPuerto)
                .listarPorPropietario(
                        PROPIETARIO_ID,
                        0,
                        100
                );
    }

    private Restaurante crearRestaurante(
            Long id,
            boolean activo) {

        Restaurante restaurante =
                new Restaurante();

        restaurante.setId(id);
        restaurante.setPropietarioId(
                PROPIETARIO_ID
        );

        restaurante.setActivo(activo);

        return restaurante;
    }
}