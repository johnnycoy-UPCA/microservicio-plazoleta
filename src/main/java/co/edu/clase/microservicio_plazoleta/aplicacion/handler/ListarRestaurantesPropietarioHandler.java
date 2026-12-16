package co.edu.clase.microservicio_plazoleta.aplicacion.handler;

import co.edu.clase.microservicio_plazoleta.aplicacion.dto.respuesta.RestauranteRespuestaDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.mapeador.RestauranteDtoMapeador;
import co.edu.clase.microservicio_plazoleta.dominio.api.ListarRestaurantesPropietarioServicioPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Restaurante;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListarRestaurantesPropietarioHandler {

    private final ListarRestaurantesPropietarioServicioPuerto
            listarRestaurantesPropietarioServicioPuerto;

    private final RestauranteDtoMapeador
            restauranteDtoMapeador;

    public ListarRestaurantesPropietarioHandler(
            ListarRestaurantesPropietarioServicioPuerto
                    listarRestaurantesPropietarioServicioPuerto,
            RestauranteDtoMapeador
                    restauranteDtoMapeador) {

        this.listarRestaurantesPropietarioServicioPuerto =
                listarRestaurantesPropietarioServicioPuerto;

        this.restauranteDtoMapeador =
                restauranteDtoMapeador;
    }

    @Transactional(readOnly = true)
    public Pagina<RestauranteRespuestaDto> ejecutar(
            Long propietarioId,
            int pagina,
            int tamano) {

        Pagina<Restaurante> resultado =
                listarRestaurantesPropietarioServicioPuerto
                        .listar(
                                propietarioId,
                                pagina,
                                tamano
                        );

        return new Pagina<>(
                resultado.getContenido()
                        .stream()
                        .map(
                                restauranteDtoMapeador
                                        ::aRespuesta
                        )
                        .toList(),
                resultado.getPaginaActual(),
                resultado.getTamanoPagina(),
                resultado.getTotalElementos(),
                resultado.getTotalPaginas(),
                resultado.isPrimera(),
                resultado.isUltima()
        );
    }
}