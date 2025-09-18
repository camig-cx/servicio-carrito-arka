package com.arka.carrito.infrastructure.adapters.output.persistence.mappers;

import com.arka.carrito.domain.entities.Carrito;
import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.valueobjects.*;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoData;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoItemData;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CarritoMapper {

    // ✅ CORRECCIÓN: Mapeo simplificado sin usar addItem()
    default CarritoData toData(Carrito carrito) {
        if (carrito == null) {
            return null;
        }

        CarritoData carritoData = new CarritoData();

        // Mapear campos básicos
        carritoData.setId(carrito.getId() != null ? carrito.getId().value() : null);
        carritoData.setClienteId(carrito.getClienteId() != null ? carrito.getClienteId().value() : null);
        carritoData.setEstado(carrito.getEstado());
        carritoData.setFechaCreacion(carrito.getFechaCreacion());
        carritoData.setFechaActualizacion(carrito.getFechaActualizacion());

        // ✅ CORRECCIÓN: Mapear items directamente sin usar addItem()
        if (carrito.getItems() != null && !carrito.getItems().isEmpty()) {
            List<CarritoItemData> itemDataList = new ArrayList<>();
            
            for (CarritoItem item : carrito.getItems()) {
                CarritoItemData itemData = new CarritoItemData();
                itemData.setId(item.getId() != null ? item.getId().value() : null);
                itemData.setProductoId(item.getProductoId().value());
                itemData.setCantidad(item.getCantidad());
                itemData.setPrecioUnitario(item.getPrecioUnitario());
                
                // ✅ ESTABLECER RELACIÓN BIDIRECCIONAL DIRECTAMENTE
                itemData.setCarrito(carritoData);
                itemDataList.add(itemData);
            }
            
            // ✅ ESTABLECER LISTA DIRECTAMENTE (no usar addItem)
            carritoData.setItems(itemDataList);
        }

        return carritoData;
    }

    // Mapeo de Data a Domain (sin cambios)
    default Carrito toDomain(CarritoData carritoData) {
        if (carritoData == null) {
            return null;
        }

        CarritoId carritoId = carritoData.getId() != null ?
                new CarritoId(carritoData.getId()) : null;
        ClienteId clienteId = carritoData.getClienteId() != null ?
                new ClienteId(carritoData.getClienteId()) : null;

        List<CarritoItem> items = mapItemsToDomain(carritoData.getItems());

        return Carrito.recrear(
                carritoId,
                clienteId,
                carritoData.getEstado(),
                items,
                carritoData.getFechaCreacion(),
                carritoData.getFechaActualizacion()
        );
    }

    default List<CarritoItem> mapItemsToDomain(List<CarritoItemData> itemDataList) {
        if (itemDataList == null) {
            return Collections.emptyList();
        }

        return itemDataList.stream()
                .map(this::toDomainItem)
                .collect(Collectors.toList());
    }

    default CarritoItem toDomainItem(CarritoItemData itemData) {
        if (itemData == null) {
            return null;
        }

        CarritoItemId itemId = itemData.getId() != null ?
                new CarritoItemId(itemData.getId()) : null;
        ProductoId productoId = itemData.getProductoId() != null ?
                new ProductoId(itemData.getProductoId()) : null;

        return CarritoItem.crear(
                itemId,
                productoId,
                itemData.getCantidad(),
                itemData.getPrecioUnitario()
        );
    }
}
