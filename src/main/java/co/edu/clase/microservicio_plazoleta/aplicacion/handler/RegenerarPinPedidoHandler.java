package co.edu.clase.microservicio_plazoleta.aplicacion.handler;

import co.edu.clase.microservicio_plazoleta.aplicacion.dto.respuesta.PedidoRespuestaDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.mapeador.PedidoDtoMapeador;
import co.edu.clase.microservicio_plazoleta.dominio.api.RegenerarPinPedidoServicioPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pedido;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegenerarPinPedidoHandler {

    private final RegenerarPinPedidoServicioPuerto
            regenerarPinPedidoServicioPuerto;

    private final PedidoDtoMapeador
            pedidoDtoMapeador;

    public RegenerarPinPedidoHandler(
            RegenerarPinPedidoServicioPuerto
                    regenerarPinPedidoServicioPuerto,
            PedidoDtoMapeador
                    pedidoDtoMapeador) {

        this.regenerarPinPedidoServicioPuerto =
                regenerarPinPedidoServicioPuerto;

        this.pedidoDtoMapeador =
                pedidoDtoMapeador;
    }

    @Transactional
    public PedidoRespuestaDto ejecutar(
            Long pedidoId,
            Long empleadoId,
            String token) {

        Pedido pedido =
                regenerarPinPedidoServicioPuerto
                        .regenerar(
                                pedidoId,
                                empleadoId,
                                token
                        );

        return pedidoDtoMapeador
                .aRespuesta(pedido);
    }
}