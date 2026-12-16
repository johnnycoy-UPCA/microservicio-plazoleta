package co.edu.clase.microservicio_plazoleta.dominio.casouso;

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
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.CategoriaError;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.EstadoPedido;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.PerfilUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegenerarPinPedidoCasoUsoTest {

    private static final Long PEDIDO_ID = 35L;
    private static final Long CLIENTE_ID = 5L;
    private static final Long EMPLEADO_ID = 37L;
    private static final Long RESTAURANTE_ID = 1L;

    private static final String TOKEN =
            "token-empleado";

    private static final String PIN_NUEVO =
            "735204";

    private static final String HASH_ANTERIOR =
            "hash-anterior";

    private static final String HASH_NUEVO =
            "hash-nuevo";

    private static final Instant FECHA_FIJA =
            Instant.parse(
                    "2026-12-11T16:00:00Z"
            );

    @Mock
    private PedidoPersistenciaPuerto
            pedidoPersistenciaPuerto;

    @Mock
    private EmpleadoConsultaPuerto
            empleadoConsultaPuerto;

    @Mock
    private ClienteContactoConsultaPuerto
            clienteContactoConsultaPuerto;

    @Mock
    private NotificacionPedidoPuerto
            notificacionPedidoPuerto;

    @Mock
    private GeneradorPinPuerto
            generadorPinPuerto;

    @Mock
    private ProtectorPinPuerto
            protectorPinPuerto;

    private RegenerarPinPedidoCasoUso casoUso;

    @BeforeEach
    void configurar() {
        ConfiguracionPin configuracion =
                new ConfiguracionPin(
                        30,
                        5,
                        true
                );

        Clock reloj = Clock.fixed(
                FECHA_FIJA,
                ZoneOffset.UTC
        );

        casoUso =
                new RegenerarPinPedidoCasoUso(
                        pedidoPersistenciaPuerto,
                        empleadoConsultaPuerto,
                        clienteContactoConsultaPuerto,
                        notificacionPedidoPuerto,
                        generadorPinPuerto,
                        protectorPinPuerto,
                        configuracion,
                        reloj
                );
    }

    @Test
    void debeRegenerarPinYNotificar() {
        Pedido pedido = crearPedidoListo();

        configurarFlujoValido(pedido);

        when(generadorPinPuerto.generar())
                .thenReturn(PIN_NUEVO);

        when(protectorPinPuerto.proteger(
                PEDIDO_ID,
                PIN_NUEVO
        )).thenReturn(HASH_NUEVO);

        when(pedidoPersistenciaPuerto.guardar(
                any(Pedido.class)
        )).thenAnswer(invocacion ->
                invocacion.getArgument(0)
        );

        Pedido resultado =
                casoUso.regenerar(
                        PEDIDO_ID,
                        EMPLEADO_ID,
                        TOKEN
                );

        assertEquals(
                EstadoPedido.LISTO,
                resultado.getEstado()
        );

        assertEquals(
                HASH_NUEVO,
                resultado.getPinHash()
        );

        assertNotEquals(
                HASH_ANTERIOR,
                resultado.getPinHash()
        );

        assertEquals(
                FECHA_FIJA,
                resultado.getPinGeneradoEn()
        );

        assertEquals(
                FECHA_FIJA.plusSeconds(1800),
                resultado.getPinExpiraEn()
        );

        assertEquals(
                0,
                resultado.getPinIntentosFallidos()
        );

        assertEquals(
                FECHA_FIJA,
                resultado.getFechaActualizacion()
        );

        verificarNotificacion();

        InOrder orden = inOrder(
                notificacionPedidoPuerto,
                pedidoPersistenciaPuerto
        );

        orden.verify(
                notificacionPedidoPuerto
        ).notificar(
                any(NotificacionPedido.class)
        );

        orden.verify(
                pedidoPersistenciaPuerto
        ).guardar(pedido);
    }

    @Test
    void debeConservarPinAnteriorSiMensajeriaFalla() {
        Pedido pedido = crearPedidoListo();

        configurarFlujoValido(pedido);

        when(generadorPinPuerto.generar())
                .thenReturn(PIN_NUEVO);

        when(protectorPinPuerto.proteger(
                PEDIDO_ID,
                PIN_NUEVO
        )).thenReturn(HASH_NUEVO);

        ExcepcionPlazoleta errorMensajeria =
                new ExcepcionPlazoleta(
                        CodigosError
                                .SERVICIO_MENSAJERIA_NO_DISPONIBLE,
                        "Mensajería no disponible",
                        CategoriaError
                                .DEPENDENCIA_EXTERNA
                );

        org.mockito.Mockito.doThrow(
                errorMensajeria
        ).when(
                notificacionPedidoPuerto
        ).notificar(
                any(NotificacionPedido.class)
        );

        assertThrows(
                ExcepcionPlazoleta.class,
                () -> casoUso.regenerar(
                        PEDIDO_ID,
                        EMPLEADO_ID,
                        TOKEN
                )
        );

        assertEquals(
                HASH_ANTERIOR,
                pedido.getPinHash()
        );

        assertEquals(
                Instant.parse(
                        "2026-12-11T14:00:00Z"
                ),
                pedido.getPinGeneradoEn()
        );

        assertEquals(
                4,
                pedido.getPinIntentosFallidos()
        );

        verify(
                pedidoPersistenciaPuerto,
                never()
        ).guardar(
                any(Pedido.class)
        );
    }

    @Test
    void debeRechazarRegeneracionVigenteEnProduccion() {
        ConfiguracionPin configuracion =
                new ConfiguracionPin(
                        30,
                        5,
                        false
                );

        RegenerarPinPedidoCasoUso
                casoUsoProductivo =
                new RegenerarPinPedidoCasoUso(
                        pedidoPersistenciaPuerto,
                        empleadoConsultaPuerto,
                        clienteContactoConsultaPuerto,
                        notificacionPedidoPuerto,
                        generadorPinPuerto,
                        protectorPinPuerto,
                        configuracion,
                        Clock.fixed(
                                FECHA_FIJA,
                                ZoneOffset.UTC
                        )
                );

        Pedido pedido = crearPedidoListo();

        pedido.setPinExpiraEn(
                FECHA_FIJA.plusSeconds(600)
        );

        pedido.setPinIntentosFallidos(2);

        // configurarFlujoValido(pedido);

		when(empleadoConsultaPuerto.validar(
				EMPLEADO_ID,
				TOKEN
		)).thenReturn(crearEmpleado());

		when(pedidoPersistenciaPuerto.buscarPorId(
				PEDIDO_ID
		)).thenReturn(Optional.of(pedido));

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () ->
                                casoUsoProductivo
                                        .regenerar(
                                                PEDIDO_ID,
                                                EMPLEADO_ID,
                                                TOKEN
                                        )
                );

        assertEquals(
                CodigosError
                        .REGENERACION_PIN_NO_PERMITIDA,
                excepcion.getCodigo()
        );

		verify(
				clienteContactoConsultaPuerto,
				never()
		).consultar(any());

        verify(
                generadorPinPuerto,
                never()
        ).generar();

		verify(
				protectorPinPuerto,
				never()
		).proteger(
				any(),
				any()
		);

        verify(
                notificacionPedidoPuerto,
                never()
        ).notificar(
                any(NotificacionPedido.class)
        );

		verify(
				pedidoPersistenciaPuerto,
				never()
		).guardar(
				any(Pedido.class)
		);

    }

    @Test
    void debePermitirRegeneracionExpiradaEnProduccion() {
        ConfiguracionPin configuracion =
                new ConfiguracionPin(
                        30,
                        5,
                        false
                );

        RegenerarPinPedidoCasoUso
                casoUsoProductivo =
                new RegenerarPinPedidoCasoUso(
                        pedidoPersistenciaPuerto,
                        empleadoConsultaPuerto,
                        clienteContactoConsultaPuerto,
                        notificacionPedidoPuerto,
                        generadorPinPuerto,
                        protectorPinPuerto,
                        configuracion,
                        Clock.fixed(
                                FECHA_FIJA,
                                ZoneOffset.UTC
                        )
                );

        Pedido pedido = crearPedidoListo();

        pedido.setPinExpiraEn(
                FECHA_FIJA.minusSeconds(1)
        );

        configurarFlujoValido(pedido);

        when(generadorPinPuerto.generar())
                .thenReturn(PIN_NUEVO);

        when(protectorPinPuerto.proteger(
                PEDIDO_ID,
                PIN_NUEVO
        )).thenReturn(HASH_NUEVO);

        when(pedidoPersistenciaPuerto.guardar(
                pedido
        )).thenReturn(pedido);

        Pedido resultado =
                casoUsoProductivo.regenerar(
                        PEDIDO_ID,
                        EMPLEADO_ID,
                        TOKEN
                );

        assertEquals(
                HASH_NUEVO,
                resultado.getPinHash()
        );
    }

    @Test
    void debeRechazarEmpleadoNoAsignado() {
        Pedido pedido = crearPedidoListo();

        pedido.setEmpleadoAsignadoId(99L);

        when(empleadoConsultaPuerto.validar(
                EMPLEADO_ID,
                TOKEN
        )).thenReturn(crearEmpleado());

        when(pedidoPersistenciaPuerto.buscarPorId(
                PEDIDO_ID
        )).thenReturn(Optional.of(pedido));

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.regenerar(
                                PEDIDO_ID,
                                EMPLEADO_ID,
                                TOKEN
                        )
                );

        assertEquals(
                CodigosError
                        .EMPLEADO_NO_ASIGNADO_AL_PEDIDO,
                excepcion.getCodigo()
        );

        verify(
                notificacionPedidoPuerto,
                never()
        ).notificar(
                any(NotificacionPedido.class)
        );
    }

    @Test
    void debeRechazarPedidoQueNoEstaListo() {
        Pedido pedido = crearPedidoListo();

        pedido.setEstado(
                EstadoPedido.ENTREGADO
        );

        when(empleadoConsultaPuerto.validar(
                EMPLEADO_ID,
                TOKEN
        )).thenReturn(crearEmpleado());

        when(pedidoPersistenciaPuerto.buscarPorId(
                PEDIDO_ID
        )).thenReturn(Optional.of(pedido));

        ExcepcionPlazoleta excepcion =
                assertThrows(
                        ExcepcionPlazoleta.class,
                        () -> casoUso.regenerar(
                                PEDIDO_ID,
                                EMPLEADO_ID,
                                TOKEN
                        )
                );

        assertEquals(
                CodigosError.PEDIDO_NO_LISTO,
                excepcion.getCodigo()
        );
    }

    private void configurarFlujoValido(
            Pedido pedido) {

        when(empleadoConsultaPuerto.validar(
                EMPLEADO_ID,
                TOKEN
        )).thenReturn(crearEmpleado());

        when(pedidoPersistenciaPuerto.buscarPorId(
                PEDIDO_ID
        )).thenReturn(Optional.of(pedido));

        when(clienteContactoConsultaPuerto
                .consultar(CLIENTE_ID))
                .thenReturn(
                        new ContactoCliente(
                                CLIENTE_ID,
                                "+573001234567",
                                Boolean.TRUE
                        )
                );
    }

    private void verificarNotificacion() {
        ArgumentCaptor<NotificacionPedido>
                captor =
                ArgumentCaptor.forClass(
                        NotificacionPedido.class
                );

        verify(
                notificacionPedidoPuerto
        ).notificar(captor.capture());

        NotificacionPedido notificacion =
                captor.getValue();

        assertEquals(
                PEDIDO_ID,
                notificacion.getPedidoId()
        );

        assertEquals(
                "+573001234567",
                notificacion.getCelular()
        );

        assertEquals(
                "Nuevo PIN para reclamar "
                        + "el pedido: "
                        + PIN_NUEVO,
                notificacion.getMensaje()
        );
    }

    private EmpleadoValidacion crearEmpleado() {
        return new EmpleadoValidacion(
                EMPLEADO_ID,
                PerfilUsuario.EMPLEADO,
                RESTAURANTE_ID,
                Boolean.TRUE
        );
    }

    private Pedido crearPedidoListo() {
        Pedido pedido = new Pedido();

        pedido.setId(PEDIDO_ID);
        pedido.setClienteId(CLIENTE_ID);
        pedido.setRestauranteId(
                RESTAURANTE_ID
        );

        pedido.setEmpleadoAsignadoId(
                EMPLEADO_ID
        );

        pedido.setEstado(
                EstadoPedido.LISTO
        );

        pedido.setPinHash(
                HASH_ANTERIOR
        );

        pedido.setPinGeneradoEn(
                Instant.parse(
                        "2026-12-11T14:00:00Z"
                )
        );

        pedido.setPinExpiraEn(
                Instant.parse(
                        "2026-12-11T14:30:00Z"
                )
        );

        pedido.setPinIntentosFallidos(4);

        pedido.setFechaActualizacion(
                Instant.parse(
                        "2026-12-11T14:00:00Z"
                )
        );

        pedido.setVersion(3L);

        return pedido;
    }
}