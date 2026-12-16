package co.edu.clase.microservicio_plazoleta.dominio.api;

import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pagina;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Restaurante;

public interface ListarRestaurantesPropietarioServicioPuerto {

    Pagina<Restaurante> listar(
            Long propietarioId,
            int pagina,
            int tamano
    );
}