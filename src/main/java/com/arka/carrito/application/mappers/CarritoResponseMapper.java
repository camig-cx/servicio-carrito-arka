package com.arka.carrito.application.mappers;

import com.arka.carrito.application.dtos.responses.CarritoResponseDTO;
import com.arka.carrito.application.dtos.responses.ItemCarritoResponseDTO;
import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.valueobjects.CarritoId;
import com.arka.carrito.domain.valueobjects.ClienteId;
import com.arka.carrito.domain.valueobjects.CarritoItemId;
import com.arka.carrito.domain.valueobjects.ProductoId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CarritoResponseMapper {

    @Mapping(source = "id", target = "id", qualifiedByName = "carritoIdToLong")
    @Mapping(source = "clienteId", target = "clienteId", qualifiedByName = "clienteIdToLong")
    @Mapping(source = "items", target = "items", qualifiedByName = "mapItemsToResponse")
    @Mapping(source = "carrito", target = "total", qualifiedByName = "calcularTotal")
    CarritoResponseDTO toCarritoResponseDTO(Carrito carrito);

    default List<CarritoResponseDTO> toCarritoResponseDTOList(List<Carrito> carritos) {
        return carritos.stream()
                .map(this::toCarritoResponseDTO)
                .collect(Collectors.toList());
    }

    @Mapping(source = "id", target = "id", qualifiedByName = "carritoItemIdToLong")
    @Mapping(source = "productoId", target = "productoId", qualifiedByName = "productoIdToLong")
    @Mapping(source = "item", target = "subtotal", qualifiedByName = "calcularSubtotal")
    ItemCarritoResponseDTO toItemCarritoResponseDTO(CarritoItem item);

    default List<ItemCarritoResponseDTO> toItemCarritoResponseDTOList(List<CarritoItem> items) {
        return items.stream()
                .map(this::toItemCarritoResponseDTO)
                .collect(Collectors.toList());
    }

    @Named("carritoIdToLong")
    default Long carritoIdToLong(CarritoId carritoId) {
        return carritoId != null ? carritoId.value() : null;
    }

    @Named("clienteIdToLong")
    default Long clienteIdToLong(ClienteId clienteId) {
        return clienteId != null ? clienteId.value() : null;
    }

    @Named("carritoItemIdToLong")
    default Long carritoItemIdToLong(CarritoItemId carritoItemId) {
        return carritoItemId != null ? carritoItemId.value() : null;
    }

    @Named("productoIdToLong")
    default Long productoIdToLong(ProductoId productoId) {
        return productoId != null ? productoId.value() : null;
    }

    @Named("mapItemsToResponse")
    default List<ItemCarritoResponseDTO> mapItemsToResponse(List<CarritoItem> items) {
        if (items == null) {
            return null;
        }
        return items.stream()
                .map(this::toItemCarritoResponseDTO)
                .collect(Collectors.toList());
    }

    @Named("calcularTotal")
    default BigDecimal calcularTotal(Carrito carrito) {
        return carrito.calcularTotal();
    }

    @Named("calcularSubtotal")
    default BigDecimal calcularSubtotal(CarritoItem item) {
        return item.calcularSubtotal();
    }
}