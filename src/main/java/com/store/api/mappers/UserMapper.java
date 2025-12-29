package com.store.api.mappers;

import com.store.api.dtos.RegisterUserRequest;
import com.store.api.dtos.UpdateUserRequest;
import com.store.api.dtos.UserDto;
import com.store.api.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for User entity.
 * Converts between User entities and UserDto objects.
 *
 * Following the pattern shown in lessons 18-19, 25-26:
 * - Lesson 18-19: Mapping entities to DTOs to keep API responses stable
 *   and secure (not exposing passwords)
 * - Lesson 25: Separate DTO for registration (includes password, not id)
 * - Lesson 26: Update method with @MappingTarget for updating existing entities
 *
 * MapStruct generates mapping code at compile time,
 * making it blazing fast, type-safe, and free of runtime overhead.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    /**
     * Maps a User entity to a UserDto.
     * Only exposes id, name, and email - NOT password.
     *
     * As shown in lesson 18 - we use DTOs to prevent password exposure
     * and keep API responses stable even when domain model changes.
     *
     * @param user the user entity
     * @return the user DTO
     */
    @Mapping(target = "name", expression = "java(user.getFullName())")
    UserDto toDto(User user);

    /**
     * Maps a list of User entities to a list of UserDtos.
     *
     * @param users the list of user entities
     * @return the list of user DTOs
     */
    List<UserDto> toDtoList(List<User> users);

    /**
     * Maps a RegisterUserRequest DTO to a User entity.
     *
     * As shown in lesson 25 - we use a separate DTO for registration
     * because it includes password but not id.
     *
     * Note: Password hashing should be done in the service layer,
     * not in the mapper.
     *
     * @param request the registration request DTO
     * @return the user entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "cart", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(source = "name", target = "firstName")
    @Mapping(target = "lastName", constant = "")
    User toEntity(RegisterUserRequest request);

    /**
     * Updates an existing User entity with data from UpdateUserRequest.
     *
     * As shown in lesson 26 - we use @MappingTarget to update
     * existing entities rather than creating new ones.
     *
     * @param request the update request DTO
     * @param user the user entity to update (annotated with @MappingTarget)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "cart", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(source = "name", target = "firstName")
    @Mapping(target = "lastName", constant = "")
    void update(UpdateUserRequest request, @MappingTarget User user);

    /**
     * Maps a UserDto back to a User entity.
     * Note: This will not set the password field.
     *
     * @param userDto the user DTO
     * @return the user entity
     */
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "cart", ignore = true)
    @Mapping(target = "orders", ignore = true)
    User toEntity(UserDto userDto);
}
