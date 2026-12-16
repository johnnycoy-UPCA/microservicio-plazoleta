package co.edu.clase.microservicio_plazoleta.infraestructura.salida.persistencia.repositorio;

import co.edu.clase.microservicio_plazoleta.infraestructura.salida.persistencia.entidad.RestauranteEntidad;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prueba")
@Transactional
class RestauranteJpaRepositorioTest {

    private static final Long PROPIETARIO_ID = 12L;
    private static final Long OTRO_PROPIETARIO_ID = 25L;

    @Autowired
    private RestauranteJpaRepositorio
            restauranteJpaRepositorio;

    private Long restauranteActivoId;
    private Long restauranteInactivoId;
    private Long restauranteAjenoId;

    @BeforeEach
    void prepararDatos() {

        restauranteActivoId =
                restauranteJpaRepositorio.saveAndFlush(
                        crearRestaurante(
                                "Restaurante activo",
                                PROPIETARIO_ID,
                                true
                        )
                ).getId();

        restauranteInactivoId =
                restauranteJpaRepositorio.saveAndFlush(
                        crearRestaurante(
                                "Restaurante inactivo",
                                PROPIETARIO_ID,
                                false
                        )
                ).getId();

        restauranteAjenoId =
                restauranteJpaRepositorio.saveAndFlush(
                        crearRestaurante(
                                "Restaurante ajeno",
                                OTRO_PROPIETARIO_ID,
                                true
                        )
                ).getId();
    }

    @Test
    void debeListarRestaurantesDelPropietario() {

        Page<RestauranteEntidad> resultado =
                consultar(PROPIETARIO_ID, 0, 100);

        List<Long> identificadores =
                resultado.getContent()
                        .stream()
                        .map(restaurante ->
                                restaurante.getId()
                        )
                        .toList();

        assertTrue(
                identificadores.contains(restauranteActivoId)
        );

        assertTrue(
                identificadores.contains(restauranteInactivoId)
        );

        assertFalse(
                identificadores.contains(restauranteAjenoId)
        );

        assertTrue(
                resultado.getContent()
                        .stream()
                        .allMatch(restaurante ->
                                PROPIETARIO_ID.equals(
                                        restaurante.getPropietarioId()
                                )
                        )
        );
    }

    @Test
    void debeIncluirActivosEInactivos() {

        Page<RestauranteEntidad> resultado =
                consultar(PROPIETARIO_ID, 0, 100);

        RestauranteEntidad activo =
                resultado.getContent()
                        .stream()
                        .filter(restaurante ->
                                restauranteActivoId.equals(
                                        restaurante.getId()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        RestauranteEntidad inactivo =
                resultado.getContent()
                        .stream()
                        .filter(restaurante ->
                                restauranteInactivoId.equals(
                                        restaurante.getId()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        assertTrue(activo.getActivo());
        assertFalse(inactivo.getActivo());
    }

    @Test
    void debeExcluirRestaurantesDeOtroPropietario() {

        Page<RestauranteEntidad> resultado =
                consultar(PROPIETARIO_ID, 0, 100);

        assertTrue(
                resultado.getContent()
                        .stream()
                        .noneMatch(restaurante ->
                                restauranteAjenoId.equals(
                                        restaurante.getId()
                                )
                        )
        );
    }

    @Test
    void debeOrdenarPorIdAscendente() {

        Page<RestauranteEntidad> resultado =
                consultar(PROPIETARIO_ID, 0, 100);

        List<Long> identificadores =
                resultado.getContent()
                        .stream()
                        .map(restaurante ->
                                restaurante.getId()
                        )
                        .toList();

        for (int indice = 1;
             indice < identificadores.size();
             indice++) {

            assertTrue(
                    identificadores.get(indice - 1)
                            < identificadores.get(indice)
            );
        }
    }

    @Test
    void debeRespetarPaginacion() {

        Page<RestauranteEntidad> primeraPagina =
                consultar(PROPIETARIO_ID, 0, 1);

        Page<RestauranteEntidad> segundaPagina =
                consultar(PROPIETARIO_ID, 1, 1);

        assertEquals(
                1,
                primeraPagina.getContent().size()
        );

        assertEquals(
                1,
                segundaPagina.getContent().size()
        );

        assertNotEquals(
                primeraPagina.getContent().get(0).getId(),
                segundaPagina.getContent().get(0).getId()
        );

        assertEquals(0, primeraPagina.getNumber());
        assertEquals(1, segundaPagina.getNumber());
        assertEquals(1, primeraPagina.getSize());
        assertEquals(1, segundaPagina.getSize());
    }

    @Test
    void debeDevolverPaginaVaciaParaPropietarioSinRestaurantes() {

        Page<RestauranteEntidad> resultado =
                consultar(999999L, 0, 10);

        assertTrue(resultado.getContent().isEmpty());
        assertEquals(0, resultado.getTotalElements());
    }

    private Page<RestauranteEntidad> consultar(
            Long propietarioId,
            int pagina,
            int tamano) {

        return restauranteJpaRepositorio
                .findByPropietarioIdOrderByIdAsc(
                        propietarioId,
                        PageRequest.of(pagina, tamano)
                );
    }

    private RestauranteEntidad crearRestaurante(
            String nombre,
            Long propietarioId,
            boolean activo) {

        String identificador =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12);

        LocalDateTime ahora =
                LocalDateTime.now();

        RestauranteEntidad restaurante =
                new RestauranteEntidad();

        restaurante.setNombre(nombre);
        restaurante.setNit(identificador);
        restaurante.setDireccion(
                "Calle 72 # 45-10"
        );
        restaurante.setCelular(
                "+573001234567"
        );
        restaurante.setUrlLogo(
                "https://ejemplo.com/logo.png"
        );
        restaurante.setPropietarioId(propietarioId);
        restaurante.setActivo(activo);
        restaurante.setFechaCreacion(ahora);
        restaurante.setFechaActualizacion(ahora);

        return restaurante;
    }
}