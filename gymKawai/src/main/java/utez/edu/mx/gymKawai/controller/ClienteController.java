package utez.edu.mx.gymKawai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.gymKawai.controller.dto.RequestBloqueoDto;
import utez.edu.mx.gymKawai.controller.dto.RequestClienteDto;
import utez.edu.mx.gymKawai.controller.dto.RequestCrearContratoDto;
import utez.edu.mx.gymKawai.controller.dto.RequestRegistrarPagoDto;
import utez.edu.mx.gymKawai.controller.dto.ResponseEstadoCuentaDto;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.model.contrato.Contrato;
import utez.edu.mx.gymKawai.model.pago.Pago;
import utez.edu.mx.gymKawai.security.Roles;
import utez.edu.mx.gymKawai.service.ClienteService;
import utez.edu.mx.gymKawai.service.ContratoService;
import utez.edu.mx.gymKawai.service.PagoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/myservices")
@CrossOrigin("*")
public class ClienteController {

    private final ClienteService clienteService;
    private final ContratoService contratoService;
    private final PagoService pagoService;

    public ClienteController(ClienteService clienteService, ContratoService contratoService, PagoService pagoService) {
        this.clienteService = clienteService;
        this.contratoService = contratoService;
        this.pagoService = pagoService;
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/crear-cliente")
    public ResponseEntity<Cliente> crearCliente(@RequestBody @Valid RequestClienteDto payload) {
        return ResponseEntity.status(201).body(clienteService.crearCliente(payload));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/listar-clientes")
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.status(200).body(clienteService.listarClientes());
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/consultar-cliente/{id}")
    public ResponseEntity<Cliente> consultarCliente(@PathVariable Long id) {
        return ResponseEntity.status(200).body(clienteService.consultarCliente(id));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/consultar-cliente-curp/{curp}")
    public ResponseEntity<Cliente> consultarClientePorCurp(@PathVariable String curp) {
        return ResponseEntity.status(200).body(clienteService.consultarClientePorCurp(curp));
    }

    @Roles(Roles.RECEPCION)
    @PutMapping("/actualizar-cliente/{id}")
    public ResponseEntity<Cliente> actualizarCliente(@PathVariable Long id, @RequestBody @Valid RequestClienteDto payload) {
        return ResponseEntity.status(200).body(clienteService.actualizarCliente(id, payload));
    }

    @Roles(Roles.RECEPCION)
    @PatchMapping("/bloqueo-cliente/{id}")
    public ResponseEntity<Cliente> cambiarBloqueo(@PathVariable Long id, @RequestBody @Valid RequestBloqueoDto payload) {
        return ResponseEntity.status(200).body(clienteService.cambiarBloqueo(id, payload));
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/crear-contrato")
    public ResponseEntity<Contrato> crearContrato(@RequestBody @Valid RequestCrearContratoDto payload) {
        return ResponseEntity.status(201).body(contratoService.crearContrato(payload));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/listar-contratos")
    public ResponseEntity<List<Contrato>> listarContratos() {
        return ResponseEntity.status(200).body(contratoService.listarContratos());
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/consultar-contrato/{id}")
    public ResponseEntity<Contrato> consultarContrato(@PathVariable Long id) {
        return ResponseEntity.status(200).body(contratoService.consultarContrato(id));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/contratos-cliente/{id}")
    public ResponseEntity<List<Contrato>> consultarContratosCliente(@PathVariable Long id) {
        return ResponseEntity.status(200).body(contratoService.consultarContratosCliente(id));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/estado-cuenta/{id}")
    public ResponseEntity<ResponseEstadoCuentaDto> estadoCuenta(@PathVariable Long id) {
        return ResponseEntity.status(200).body(contratoService.estadoCuenta(id));
    }

    @Roles(Roles.RECEPCION)
    @PatchMapping("/cancelar-contrato/{id}")
    public ResponseEntity<Contrato> cancelarContrato(@PathVariable Long id) {
        return ResponseEntity.status(200).body(contratoService.cancelarContrato(id));
    }

    @Roles({Roles.ADMINISTRADOR, Roles.RECEPCION})
    @PostMapping("/revisar-pagos")
    public ResponseEntity<Map<String, String>> revisarPagos() {
        contratoService.revisarPagos();
        return ResponseEntity.status(200).body(Map.of("mensaje", "Estados de pago actualizados"));
    }

    @Roles(Roles.RECEPCION)
    @PostMapping("/registrar-pago")
    public ResponseEntity<Pago> registrarPago(@RequestBody @Valid RequestRegistrarPagoDto payload) {
        return ResponseEntity.status(201).body(pagoService.registrarPago(payload));
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/listar-pagos")
    public ResponseEntity<List<Pago>> listarPagos() {
        return ResponseEntity.status(200).body(pagoService.listarPagos());
    }

    @Roles(Roles.RECEPCION)
    @GetMapping("/pagos-contrato/{id}")
    public ResponseEntity<List<Pago>> consultarPagosContrato(@PathVariable Long id) {
        return ResponseEntity.status(200).body(pagoService.consultarPagosContrato(id));
    }
}
