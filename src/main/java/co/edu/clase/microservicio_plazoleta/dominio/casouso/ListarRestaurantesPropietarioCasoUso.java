package co.edu.clase.microservicio_plazoleta.dominio.casouso;

import co.edu.clase.microservicio_plazoleta.dominio.api.ListarRestaurantesPropietarioServicioPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.excepcion.ExcepcionPlazoleta;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Restaurante;
import co.edu.clase.microservicio_plazoleta.dominio.spi.RestaurantePersistenciaPuerto;
import co.edu.clase.microservicio_plazoleta.util.constantes.CodigosError;
import co.edu.clase.microservicio_plazoleta.util.constantes.MensajesError;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.CategoriaError;

public class ListarRestaurantesPropietarioCasoUso
        implements ListarRestaurantesPropietarioServicioPuerto {

    private static final int TAMANO_MAXIMO = 100;

    private final RestaurantePersistenciaPuerto
            restaurantePersistenciaPuerto;

    public ListarRestaurantesPropietarioCasoUso(
            RestaurantePersistenciaPuerto
                    restaurantePersistenciaPuerto) {

        this.restaurantePersistenciaPuerto =
                restaurantePersistenciaPuerto;
    }

    @Override
    public Pagina<Restaurante> listar(
            Long propietarioId,
            int pagina,
            int tamano) {

        // if (propietarioId == null
        //         || propietarioId <= 0) {

        //     throw new IllegalArgumentException(
        //             "El identificador del propietario "
        //                     + "debe ser positivo"
        //     );
        // }

        // if (pagina < 0
        //         || tamano < 1
        //         || tamano > TAMANO_MAXIMO) {

        //     throw new IllegalArgumentException(
        //             "Los parámetros de paginación "
        //                     + "son inválidos"
        //     );
        // }

        validarPropietario(propietarioId);
        validarPaginacion(pagina, tamano);

        return restaurantePersistenciaPuerto
                .listarPorPropietario(
                        propietarioId,
                        pagina,
                        tamano
                );
    }

	private void validarPropietario(
			Long propietarioId) {

		if (propietarioId == null
				|| propietarioId <= 0) {

			throw new ExcepcionPlazoleta(
					CodigosError.SOLICITUD_INVALIDA,
					MensajesError.SOLICITUD_INVALIDA,
					CategoriaError.VALIDACION
			);
		}
	}

	private void validarPaginacion(
			int pagina,
			int tamano) {

		if (pagina < 0) {
			throw new ExcepcionPlazoleta(
					CodigosError.PAGINA_INVALIDA,
					MensajesError.PAGINA_INVALIDA,
					CategoriaError.VALIDACION
			);
		}

		if (tamano < 1
				|| tamano > TAMANO_MAXIMO) {

			throw new ExcepcionPlazoleta(
					CodigosError.TAMANO_PAGINA_INVALIDO,
					MensajesError.TAMANO_PAGINA_INVALIDO,
					CategoriaError.VALIDACION
			);
		}
	}
}