package com.dovakin0007.user_server_grpc.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="users")
public record UserModel(
        @Id String id,
        String name,
        String email,
        String avatarUrl,
        String createdAt,
        String updatedAt,
        String bio
) {
    public static com.dovakin0007.userservice.User toProto(UserModel entity) {
        return com.dovakin0007.userservice.User.newBuilder()
                .setId(entity.id())
                .setName(entity.name())
                .setEmail(entity.email())
                .setAvatarUrl(entity.avatarUrl() == null ? "" : entity.avatarUrl())
                .setCreatedAt(entity.createdAt())
                .setUpdatedAt(entity.updatedAt())
                .setBio(entity.bio() == null ? "" : entity.bio())
                .build();
    }
    public static UserModel toEntity(com.dovakin0007.userservice.User proto) {
        return new UserModel(
                proto.getId(),
                proto.getName(),
                proto.getEmail(),
                proto.getAvatarUrl(),
                proto.getCreatedAt(),
                proto.getUpdatedAt(),
                proto.getBio()
        );
    }
}
