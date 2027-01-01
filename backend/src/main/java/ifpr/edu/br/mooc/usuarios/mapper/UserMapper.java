package ifpr.edu.br.mooc.usuarios.mapper;

import ifpr.edu.br.mooc.usuarios.User;
import ifpr.edu.br.mooc.usuarios.dto.CreateUserRequest;
import ifpr.edu.br.mooc.usuarios.dto.UpdateUserRequest;
import ifpr.edu.br.mooc.usuarios.dto.UserListResponse;
import ifpr.edu.br.mooc.usuarios.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "password", ignore = true) // Password will be encoded in service
    @Mapping(target = "termsVersion", ignore = true) // O aceite é registrado no serviço
    @Mapping(target = "termsAcceptedAt", ignore = true)
    @Mapping(target = "lastAccessAt", ignore = true)
    @Mapping(target = "inactivityNoticeAt", ignore = true)
    User toEntity(CreateUserRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "userRole", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "fullName", ignore = true)
    @Mapping(target = "termsVersion", ignore = true)
    @Mapping(target = "termsAcceptedAt", ignore = true)
    @Mapping(target = "lastAccessAt", ignore = true)
    @Mapping(target = "inactivityNoticeAt", ignore = true)
    void updateEntityFromDto(UpdateUserRequest dto, @MappingTarget User user);

    @Mapping(target = "role", source = "userRole")
    UserListResponse toListResponse(User user);

    @Mapping(target = "role", source = "userRole")
    UserResponse toResponse(User user);
}