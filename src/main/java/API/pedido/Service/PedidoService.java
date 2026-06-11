package API.pedido.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import API.pedido.DTO.PedidoDTO;
import API.pedido.Model.Pedido;
import API.pedido.Repository.PedidoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }
    
    private PedidoDTO toDTO(Pedido p) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(p.getId());
        dto.setOrderNumber(p.getOrderNumber());
        dto.setClient(p.getClient());
        dto.setStatus(p.getStatus());
        dto.setMonto(p.getMonto());
        dto.setItems(p.getItems());
        dto.setIdCliente(p.getIdCliente());
        return dto;
    }

    private Pedido toEntity(PedidoDTO dto) {
        Pedido p = new Pedido();
        p.setId(dto.getId());
        p.setOrderNumber(dto.getOrderNumber());
        p.setClient(dto.getClient());
        p.setStatus(dto.getStatus());
        p.setMonto(dto.getMonto());
        p.setItems(dto.getItems());
        p.setIdCliente(dto.getIdCliente());
        return p;
    }

    public ResponseEntity<?> getAll() {
        List<PedidoDTO> list = pedidoRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    public ResponseEntity<?> getById(int id) {
        return pedidoRepository.findById(id)
                .map(this::toDTO)
                .map(dto -> ResponseEntity.status(HttpStatus.OK).body(dto))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    public ResponseEntity<?> create(PedidoDTO dto) {
        Pedido p = toEntity(dto);
        p.setId(0);
        Pedido saved = pedidoRepository.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    public ResponseEntity<?> update(int id, PedidoDTO dto) {
        Optional<PedidoDTO> updated = pedidoRepository.findById(id).map(existing -> {
            existing.setOrderNumber(dto.getOrderNumber());
            existing.setClient(dto.getClient());
            existing.setStatus(dto.getStatus());
            existing.setMonto(dto.getMonto());
            existing.setItems(dto.getItems());
            existing.setIdCliente(dto.getIdCliente());
            Pedido saved = pedidoRepository.save(existing);
            return toDTO(saved);
        });
        return updated.map(d -> ResponseEntity.status(HttpStatus.OK).body(d))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    public ResponseEntity<?> delete(int id) {
        return pedidoRepository.findById(id).map(entity -> {
            pedidoRepository.delete(entity);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).<Void>build();
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}

