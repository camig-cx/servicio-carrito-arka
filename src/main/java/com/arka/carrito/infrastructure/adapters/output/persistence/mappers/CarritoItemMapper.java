package com.arka.carrito.infrastructure.adapters.output.persistence.mappers;

import com.arka.carrito.domain.entities.CarritoItem;
import com.arka.carrito.domain.valueobjects.CarritoItemId;
import com.arka.carrito.domain.valueobjects.ProductoId;
import com.arka.carrito.infrastructure.adapters.output.persistence.entities.CarritoItemData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface CarritoItemMapper {

    @Mapping(source = "id", target = "id", qualifiedByName = "carritoItemIdToLong")
    @Mapping(source = "productoId", target = "productoId", qualifiedByName = "productoIdToLong")
    @Mapping(target = "carrito", ignore = true) // Ignoramos la relación bidireccional
    CarritoItemData toData(CarritoItem carritoItem);

    // Mapeo manual para toDomain usando Factory Method
    default CarritoItem toDomain(CarritoItemData carritoItemData) {
        if (carritoItemData == null) {
            return null;
        }

        CarritoItemId itemId = carritoItemData.getId() != null ?
                new CarritoItemId(carritoItemData.getId()) : null;
        ProductoId productoId = carritoItemData.getProductoId() != null ?
                new ProductoId(carritoItemData.getProductoId()) : null;

        return CarritoItem.crear(
                itemId,
                productoId,
                carritoItemData.getCantidad(),
                carritoItemData.getPrecioUnitario()
        );
    }

    @Named("carritoItemIdToLong")
    default Long carritoItemIdToLong(CarritoItemId carritoItemId) {
        return carritoItemId != null ? carritoItemId.value() : null;
    }

    @Named("productoIdToLong")
    default Long productoIdToLong(ProductoId productoId) {
        return productoId != null ? productoId.value() : null;
    }
}
