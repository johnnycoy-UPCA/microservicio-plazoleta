package co.edu.clase.microservicio_plazoleta.infraestructura.entrada.rest.controlador;

import co.edu.clase.microservicio_plazoleta.aplicacion.dto.respuesta.PaginaRespuestaDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.dto.respuesta.PedidoRespuestaDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.dto.solicitud.EntregarPedidoSolicitudDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.dto.solicitud.RealizarPedidoSolicitudDto;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.AsignarPedidoHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.CancelarPedidoHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.EntregarPedidoHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.ListarPedidosHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.MarcarPedidoListoHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.RealizarPedidoHandler;
import co.edu.clase.microservicio_plazoleta.aplicacion.handler.RegenerarPinPedidoHandler;
import co.edu.clase.microservicio_plazoleta.infraestructura.entrada.rest.seguridad.UsuarioAutenticado;
import co.edu.clase.microservicio_plazoleta.util.constantes.ConstantesApi;
import co.edu.clase.microservicio_plazoleta.util.enumeraciones.EstadoPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Pedidos",
        description = "Operaciones para gestionar pedidos"
)
@RestController
@RequestMapping(ConstantesApi.API_PEDIDOS)
public class PedidoControladorRest {

    private final RealizarPedidoHandler realizarPedidoHandler;
    private final ListarPedidosHandler listarPedidosHandler;
	private final AsignarPedidoHandler asignarPedidoHandler;
	private final MarcarPedidoListoHandler marcarPedidoListoHandler;
	private final EntregarPedidoHandler entregarPedidoHandler;
	private final CancelarPedidoHandler cancelarPedidoHandler;
	private final RegenerarPinPedidoHandler regenerarPinPedidoHandler;

    public PedidoControladorRest(
            RealizarPedidoHandler realizarPedidoHandler,
			ListarPedidosHandler listarPedidosHandler,
			AsignarPedidoHandler asignarPedidoHandler,
			MarcarPedidoListoHandler marcarPedidoListoHandler,
			EntregarPedidoHandler entregarPedidoHandler,
			CancelarPedidoHandler cancelarPedidoHandler,
			RegenerarPinPedidoHandler regenerarPinPedidoHandler) {

        this.realizarPedidoHandler = realizarPedidoHandler;
		this.listarPedidosHandler = listarPedidosHandler;
		this.asignarPedidoHandler = asignarPedidoHandler;
		this.marcarPedidoListoHandler = marcarPedidoListoHandler;
		this.entregarPedidoHandler = entregarPedidoHandler;
		this.cancelarPedidoHandler = cancelarPedidoHandler;
		this.regenerarPinPedidoHandler = regenerarPinPedidoHandler;
    }

    @Operation(
            summary = "Realizar pedido",
            description =
				"Crea un pedido para el cliente autenticado "
				+ "con platos activos de un único restaurante"
    )
    @SecurityRequirement(name = "autenticacionBearer")
    @ApiResponses({
		@ApiResponse(
			responseCode = "201",
			description = "Pedido creado correctamente"
		),
		@ApiResponse(
			responseCode = "400",
			description = "Solicitud, plato o cantidad inválida"
		),
		@ApiResponse(
			responseCode = "401",
			description = "Token ausente, inválido o expirado"
		),
		@ApiResponse(
			responseCode = "403",
			description = "El usuario no tiene perfil CLIENTE"
		),
		@ApiResponse(
			responseCode = "404",
			description = "Restaurante no encontrado"
		),
		@ApiResponse(
			responseCode = "409",
			description = "El cliente ya tiene un pedido activo"
		),
		@ApiResponse(
			responseCode = "500",
			description = "Error interno del microservicio"
		)
    })
    @PostMapping
    public ResponseEntity<PedidoRespuestaDto>
            realizarPedido(
                    @Valid @RequestBody
                    RealizarPedidoSolicitudDto solicitud,
                    @AuthenticationPrincipal
                    UsuarioAutenticado usuarioAutenticado) {

        PedidoRespuestaDto respuesta =
                realizarPedidoHandler.ejecutar(
                        solicitud,
                        usuarioAutenticado.getUsuarioId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

	@Operation(
			summary = "Listar pedidos por estado",
			description =
				"Lista de forma paginada los pedidos "
				+ "del restaurante asociado al empleado "
				+ "autenticado, filtrados por estado"
	)
	@SecurityRequirement(name = "autenticacionBearer")
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Pedidos consultados correctamente"
		),
		@ApiResponse(
			responseCode = "400",
			description = "Estado o paginación inválidos"
		),
		@ApiResponse(
			responseCode = "401",
			description = "Token ausente, inválido o expirado"
		),
		@ApiResponse(
			responseCode = "403",
			description = "El usuario no tiene perfil EMPLEADO"
		),
		@ApiResponse(
			responseCode = "502",
			description = "Microservicio Usuarios no disponible"
		)
	})
	@GetMapping
	public ResponseEntity<
			PaginaRespuestaDto<PedidoRespuestaDto>>
			listarPedidos(
					@RequestParam
					EstadoPedido estado,
					@RequestParam(
							defaultValue = "0"
					)
					int pagina,
					@RequestParam(
							defaultValue = "10"
					)
					int tamano,
					@AuthenticationPrincipal
					UsuarioAutenticado usuarioAutenticado) {

		return ResponseEntity.ok(
				listarPedidosHandler.ejecutar(
						usuarioAutenticado.getUsuarioId(),
						usuarioAutenticado.getToken(),
						estado,
						pagina,
						tamano
				)
		);
	}

	@Operation(
			summary = "Asignarse un pedido",
			description =
				"Asigna el pedido al empleado autenticado "
				+ "y cambia su estado a EN_PREPARACION"
	)
	@SecurityRequirement(name = "autenticacionBearer")
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Pedido asignado correctamente"
		),
		@ApiResponse(
			responseCode = "401",
			description = "Autenticación requerida"
		),
		@ApiResponse(
			responseCode = "403",
			description = "Perfil incorrecto o pedido de otro restaurante"
		),
		@ApiResponse(
			responseCode = "404",
			description = "Pedido no encontrado"
		),
		@ApiResponse(
			responseCode = "409",
			description = "Pedido no asignable o modificado concurrentemente"
		),
		@ApiResponse(
			responseCode = "502",
			description = "Microservicio Usuarios no disponible"
		)
	})
	@PatchMapping("/{pedidoId}/asignacion")
	public ResponseEntity<PedidoRespuestaDto>
			asignarPedido(
					@PathVariable Long pedidoId,
					@AuthenticationPrincipal
					UsuarioAutenticado usuarioAutenticado) {

		return ResponseEntity.ok(
				asignarPedidoHandler.ejecutar(
						pedidoId,
						usuarioAutenticado.getUsuarioId(),
						usuarioAutenticado.getToken()
				)
		);
	}

	@Operation(
			summary = "Marcar pedido listo",
			description =
				"Marca el pedido como LISTO y solicita "
				+ "la notificación del PIN al cliente"
	)
	@SecurityRequirement(name = "autenticacionBearer")
	@PatchMapping("/{pedidoId}/listo")
	public ResponseEntity<PedidoRespuestaDto>
			marcarPedidoListo(
					@PathVariable Long pedidoId,
					@AuthenticationPrincipal
					UsuarioAutenticado usuarioAutenticado) {

		return ResponseEntity.ok(
				marcarPedidoListoHandler.ejecutar(
						pedidoId,
						usuarioAutenticado.getUsuarioId(),
						usuarioAutenticado.getToken()
				)
		);
	}

	@Operation(
		summary = "Entregar pedido",
		description =
			"Valida el PIN y cambia el pedido "
			+ "de LISTO a ENTREGADO"
	)
	@SecurityRequirement(name = "autenticacionBearer")
	@PatchMapping("/{pedidoId}/entrega")
	public ResponseEntity<PedidoRespuestaDto>
			entregarPedido(
					@PathVariable Long pedidoId,
					@Valid @RequestBody
					EntregarPedidoSolicitudDto solicitud,
					@AuthenticationPrincipal
					UsuarioAutenticado usuarioAutenticado) {

		return ResponseEntity.ok(
				entregarPedidoHandler.ejecutar(
						pedidoId,
						usuarioAutenticado.getUsuarioId(),
						usuarioAutenticado.getToken(),
						solicitud.getPin()
				)
		);
	}

    @Operation(
            summary = "Cancelar pedido",
            description =
                "Permite al cliente cancelar un pedido propio "
                + "únicamente mientras se encuentre en estado PENDIENTE"
    )
    @SecurityRequirement(name = "autenticacionBearer")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pedido cancelado correctamente"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token ausente, inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Perfil incorrecto o el pedido pertenece a otro cliente"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Pedido no encontrado"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "El pedido no está en estado PENDIENTE o fue modificado concurrentemente"
        ),
		@ApiResponse(
			responseCode = "500",
			description = "Error interno del microservicio"
		)
    })
    @PatchMapping("/{pedidoId}/cancelacion")
    public ResponseEntity<PedidoRespuestaDto>
            cancelarPedido(
                    @PathVariable Long pedidoId,
                    @AuthenticationPrincipal
                    UsuarioAutenticado usuarioAutenticado) {

        return ResponseEntity.ok(
                cancelarPedidoHandler.ejecutar(
                        pedidoId,
                        usuarioAutenticado.getUsuarioId()
                )
        );
    }

	@Operation(
			summary = "Regenerar PIN del pedido",
			description =
					"Genera un nuevo PIN para un pedido LISTO "
					+ "y solicita una nueva notificación"
	)
	@SecurityRequirement(
			name = "autenticacionBearer"
	)
	@PostMapping(
			"/{pedidoId}/pin/regeneracion"
	)
	public ResponseEntity<PedidoRespuestaDto>
			regenerarPin(
					@PathVariable Long pedidoId,
					@AuthenticationPrincipal
					UsuarioAutenticado
							usuarioAutenticado) {

		return ResponseEntity.ok(
				regenerarPinPedidoHandler.ejecutar(
						pedidoId,
						usuarioAutenticado
								.getUsuarioId(),
						usuarioAutenticado
								.getToken()
				)
		);
	}
}