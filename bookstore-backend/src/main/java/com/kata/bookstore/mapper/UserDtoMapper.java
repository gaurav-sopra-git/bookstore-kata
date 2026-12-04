package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.UserDto;
import com.kata.bookstore.entity.User;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {

	UserDto toUserDto(User user);
}
