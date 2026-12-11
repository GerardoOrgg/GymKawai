package utez.edu.mx.gymKawai.service;

import org.springframework.stereotype.Service;
import utez.edu.mx.gymKawai.controller.dto.RequestBloqueoDto;
import utez.edu.mx.gymKawai.controller.dto.RequestClienteDto;
import utez.edu.mx.gymKawai.exception.BusinessException;
import utez.edu.mx.gymKawai.exception.NotFoundException;
import utez.edu.mx.gymKawai.model.cliente.Cliente;
import utez.edu.mx.gymKawai.repository.cliente.ClienteRepository;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final EstadoPagoService estadoPagoService;

    public ClienteService(ClienteRepository clienteRepository, EstadoPagoService estadoPagoService) {
        this.clienteRepository = clienteRepository;
        this.estadoPagoService = estadoPagoService;
    }

    public Cliente crearCliente(RequestClienteDto payload) {
        String curp = payload.getCurp().toUpperCase();
        if (clienteRepository.existsByCurp(curp)) {
            throw new BusinessException("Ya existe un cliente con esa CURP");
        }
        Cliente cliente = new Cliente();
        cliente.setNombre(payload.getNombre());
        cliente.setApellido(payload.getApellido());
        cliente.setCurp(curp);
        cliente.setTelefono(payload.getTelefono());
        cliente.setEmail(payload.getEmail());
        cliente.setEstado(EstadoPagoService.CLIENTE_SIN_PLAN);
        return clienteRepository.save(cliente);
    }

    public List<Cliente> listarClientes() {
        estadoPagoService.revisarTodos();
        return clienteRepository.findAll();
    }

    public Cliente consultarCliente(Long idCliente) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));
        return estadoPagoService.actualizarCliente(cliente);
    }

    public Cliente consultarClientePorCurp(String curp) {
        Cliente cliente = clienteRepository.findByCurp(curp.toUpperCase())
                .orElseThrow(() -> new NotFoundException("No hay un cliente con esa CURP"));
        return estadoPagoService.actualizarCliente(cliente);
    }

    public Cliente actualizarCliente(Long idCliente, RequestClienteDto payload) {
        Cliente cliente = consultarCliente(idCliente);
        String curp = payload.getCurp().toUpperCase();
        if (clienteRepository.existsByCurpAndIdNot(curp, idCliente)) {
            throw new BusinessException("La CURP ya pertenece a otro cliente");
        }
        cliente.setNombre(payload.getNombre());
        cliente.setApellido(payload.getApellido());
        cliente.setCurp(curp);
        cliente.setTelefono(payload.getTelefono());
        cliente.setEmail(payload.getEmail());
        return clienteRepository.save(cliente);
    }

    public Cliente cambiarBloqueo(Long idCliente, RequestBloqueoDto payload) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NotFoundException("El cliente no existe"));
        if (payload.getBloquear()) {
            if (payload.getMotivo() == null || payload.getMotivo().isBlank()) {
                throw new BusinessException("Indica el motivo del bloqueo");
            }
            cliente.setBloqueoManual(true);
            cliente.setMotivoBloqueo(payload.getMotivo());
        } else {
            cliente.setBloqueoManual(false);
            cliente.setMotivoBloqueo(null);
        }
        clienteRepository.save(cliente);
        return estadoPagoService.actualizarCliente(cliente);
    }
}
