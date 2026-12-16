package co.edu.clase.microservicio_plazoleta.dominio.casouso;

import co.edu.clase.microservicio_plazoleta.dominio.api.RegenerarPinPedidoServicioPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.excepcion.ExcepcionPlazoleta;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.ConfiguracionPin;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.ContactoCliente;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.EmpleadoValidacion;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.NotificacionPedido;
import co.edu.clase.microservicio_plazoleta.dominio.modelo.Pedido;
import co.edu.clase.microservicio_plazoleta.dominio.spi.ClienteContactoConsultaPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.spi.EmpleadoConsultaPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.spi.GeneradorPinPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.spi.NotificacionPedidoPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.spi.PedidoPersistenciaPuerto;
import co.edu.clase.microservicio_plazoleta.dominio.spi.ProtectorPinPuerto;
import co.edu.clase.microservicio_plazoleta.util.constantes.CodigosError;
import co.edu.clase.microservicio_plazoleta.util.constantes.MensajesError;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.CategoriaError;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.EstadoPedido;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.PerfilUsuario;

import java.time.Clock;
import java.time.Instant;

public class RegenerarPinPedidoCasoUso
        implements RegenerarPinPedidoServicioPuerto {

    private static final String MENSAJE_BASE =
            "Nuevo PIN para reclamar el pedido: ";

    private final PedidoPersistenciaPuerto
            pedidoPersistenciaPuerto;

    private final EmpleadoConsultaPuerto
            empleadoConsultaPuerto;

    private final ClienteContactoConsultaPuerto
            clienteContactoConsultaPuerto;

    private final NotificacionPedidoPuerto
            notificacionPedidoPuerto;

    private final GeneradorPinPuerto
            generadorPinPuerto;

    private final ProtectorPinPuerto
            protectorPinPuerto;

    private final ConfiguracionPin
            configuracionPin;

    private final Clock reloj;

    public RegenerarPinPedidoCasoUso(
            PedidoPersistenciaPuerto
                    pedidoPersistenciaPuerto,
            EmpleadoConsultaPuerto
                    empleadoConsultaPuerto,
            ClienteContactoConsultaPuerto
                    clienteContactoConsultaPuerto,
            NotificacionPedidoPuerto
                    notificacionPedidoPuerto,
            GeneradorPinPuerto
                    generadorPinPuerto,
            ProtectorPinPuerto
                    protectorPinPuerto,
            ConfiguracionPin configuracionPin,
            Clock reloj) {

        this.pedidoPersistenciaPuerto =
                pedidoPersistenciaPuerto;

        this.empleadoConsultaPuerto =
                empleadoConsultaPuerto;

        this.clienteContactoConsultaPuerto =
                clienteContactoConsultaPuerto;

        this.notificacionPedidoPuerto =
                notificacionPedidoPuerto;

        this.generadorPinPuerto =
                generadorPinPuerto;

        this.protectorPinPuerto =
                protectorPinPuerto;

        this.configuracionPin =
                configuracionPin;

        this.reloj = reloj;
    }

    @Override
    public Pedido regenerar(
            Long pedidoId,
            Long empleadoId,
            String token) {

        EmpleadoValidacion empleado =
                empleadoConsultaPuerto.validar(
                        empleadoId,
                        token
                );

        validarEmpleado(empleado);

        Pedido pedido =
                pedidoPersistenciaPuerto
                        .buscarPorId(pedidoId)
                        .orElseThrow(() ->
                                crearExcepcion(
                                        CodigosError
                                                .PEDIDO_NO_ENCONTRADO,
                                        MensajesError
                                                .PEDIDO_NO_ENCONTRADO,
                                        CategoriaError
                                                .NO_ENCONTRADO
                                )
                        );

        validarRestaurante(
                pedido,
                empleado
        );

        validarEmpleadoAsignado(
                pedido,
                empleadoId
        );

        validarEstado(pedido);

        Instant fechaActual =
                reloj.instant();

        validarRegeneracionPermitida(
                pedido,
                fechaActual
        );

        ContactoCliente contacto =
                clienteContactoConsultaPuerto
                        .consultar(
                                pedido.getClienteId()
                        );

        validarContacto(contacto);

        String nuevoPin =
                generadorPinPuerto.generar();

        String nuevoPinHash =
                protectorPinPuerto.proteger(
                        pedido.getId(),
                        nuevoPin
                );

        /*
         * La notificación se solicita antes de modificar
         * el pedido. Si Mensajería falla, el hash anterior
         * continúa vigente.
         */
        notificacionPedidoPuerto.notificar(
                new NotificacionPedido(
                        pedido.getId(),
                        contacto.getCelular(),
                        MENSAJE_BASE + nuevoPin
                )
        );

        pedido.setPinHash(nuevoPinHash);

        pedido.setPinGeneradoEn(
                fechaActual
        );

        pedido.setPinExpiraEn(
                fechaActual.plusSeconds(
                        configuracionPin
                                .getDuracionMinutos()
                                * 60L
                )
        );

        pedido.setPinIntentosFallidos(0);

        pedido.setFechaActualizacion(
                fechaActual
        );

        return pedidoPersistenciaPuerto
                .guardar(pedido);
    }

    private void validarEmpleado(
            EmpleadoValidacion empleado) {

        boolean invalido =
                empleado == null
                        || empleado
                        .getRestauranteId() == null
                        || !Boolean.TRUE.equals(
                        empleado.getActivo()
                )
                        || !PerfilUsuario
                        .EMPLEADO
                        .equals(
                                empleado.getPerfil()
                        );

        if (invalido) {
            throw crearExcepcion(
                    CodigosError
                            .EMPLEADO_NO_VALIDO,
                    MensajesError
                            .EMPLEADO_NO_VALIDO,
                    CategoriaError
                            .ACCESO_DENEGADO
            );
        }
    }

    private void validarRestaurante(
            Pedido pedido,
            EmpleadoValidacion empleado) {

        if (!empleado
                .getRestauranteId()
                .equals(
                        pedido.getRestauranteId()
                )) {

            throw crearExcepcion(
                    CodigosError
                            .PEDIDO_NO_PERTENECE_RESTAURANTE,
                    MensajesError
                            .PEDIDO_NO_PERTENECE_RESTAURANTE,
                    CategoriaError
                            .ACCESO_DENEGADO
            );
        }
    }

    private void validarEmpleadoAsignado(
            Pedido pedido,
            Long empleadoId) {

        if (!empleadoId.equals(
                pedido.getEmpleadoAsignadoId()
        )) {
            throw crearExcepcion(
                    CodigosError
                            .EMPLEADO_NO_ASIGNADO_AL_PEDIDO,
                    MensajesError
                            .EMPLEADO_NO_ASIGNADO_AL_PEDIDO,
                    CategoriaError
                            .ACCESO_DENEGADO
            );
        }
    }

    private void validarEstado(
            Pedido pedido) {

        if (!EstadoPedido.LISTO.equals(
                pedido.getEstado()
        )) {
            throw crearExcepcion(
                    CodigosError.PEDIDO_NO_LISTO,
                    MensajesError.PEDIDO_NO_LISTO,
                    CategoriaError.CONFLICTO
            );
        }
    }

    private void validarRegeneracionPermitida(
            Pedido pedido,
            Instant fechaActual) {

        if (configuracionPin
                .isPermitirRegeneracionVigente()) {
            return;
        }

        boolean expirado =
                pedido.getPinExpiraEn() == null
                        || !fechaActual.isBefore(
                        pedido.getPinExpiraEn()
                );

        int intentos =
                pedido.getPinIntentosFallidos()
                        == null
                        ? 0
                        : pedido
                        .getPinIntentosFallidos();

        boolean bloqueado =
                intentos
                        >= configuracionPin
                        .getMaximoIntentos();

        if (!expirado && !bloqueado) {
            throw crearExcepcion(
                    CodigosError
                            .REGENERACION_PIN_NO_PERMITIDA,
                    MensajesError
                            .REGENERACION_PIN_NO_PERMITIDA,
                    CategoriaError.CONFLICTO
            );
        }
    }

    private void validarContacto(
            ContactoCliente contacto) {

        boolean invalido =
                contacto == null
                        || contacto.getCelular()
                        == null
                        || contacto.getCelular()
                        .isBlank()
                        || !Boolean.TRUE.equals(
                        contacto.getActivo()
                );

        if (invalido) {
            throw crearExcepcion(
                    CodigosError
                            .CONTACTO_CLIENTE_NO_DISPONIBLE,
                    MensajesError
                            .CONTACTO_CLIENTE_NO_DISPONIBLE,
                    CategoriaError.VALIDACION
            );
        }
    }

    private ExcepcionPlazoleta crearExcepcion(
            String codigo,
            String mensaje,
            CategoriaError categoria) {

        return new ExcepcionPlazoleta(
                codigo,
                mensaje,
                categoria
        );
    }
}