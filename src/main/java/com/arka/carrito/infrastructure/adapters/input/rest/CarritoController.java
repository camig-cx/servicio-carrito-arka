package com.arka.carrito.infrastructure.adapters.input.rest;

import com.arka.carrito.application.dtos.requests.AgregarItemRequestDTO;
import com.arka.carrito.application.dtos.requests.ActualizarCantidadItemRequestDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;
import com.arka.carrito.application.dtos.responses.CarritoResponseConStockDTO;
import com.arka.carrito.domain.ports.input.GestionarCarritoInputPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carritos")
@RequiredArgsConstructor
public class CarritoController {

    private final GestionarCarritoInputPort gestionarCarritoInputPort;

    @PostMapping("/agregar")
    public ResponseEntity<CarritoResponseConStockDTO> agregarItem(@Valid @RequestBody AgregarItemRequestDTO request) {
        CarritoResponseConStockDTO response = gestionarCarritoInputPort.agregarItem(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarritoResponseDTO> obtenerCarritoPorId(@PathVariable Long id) {
        CarritoResponseDTO response = gestionarCarritoInputPort.obtenerCarritoPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<CarritoResponseDTO> obtenerCarritoPorClienteId(@PathVariable Long clienteId) {
        CarritoResponseDTO response = gestionarCarritoInputPort.obtenerCarritoPorClienteId(clienteId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/items")
    public ResponseEntity<CarritoResponseConStockDTO> actualizarCantidadItem(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarCantidadItemRequestDTO request) {
        CarritoResponseConStockDTO response = gestionarCarritoInputPort.actualizarCantidadItem(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<CarritoResponseConStockDTO> eliminarItem(@PathVariable Long id, @PathVariable Long itemId) {
        CarritoResponseConStockDTO response = gestionarCarritoInputPort.eliminarItem(id, itemId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCarrito(@PathVariable Long id) {
        gestionarCarritoInputPort.eliminarCarrito(id);
        return ResponseEntity.noContent().build();
    }
}
