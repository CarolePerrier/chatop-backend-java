package com.chatop.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.chatop.dto.RentalRequest;
import com.chatop.dto.RentalResponse;
import com.chatop.entity.Rental;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface RentalMapper {

    @Mapping(source = "owner.id", target = "ownerId")
    RentalResponse toResponse(Rental rental);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "surface", target = "surface")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "description", target = "description")
    Rental toEntity(RentalRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "surface", target = "surface")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "description", target = "description")
    void updateEntity(RentalRequest request, @MappingTarget Rental rental);
}
