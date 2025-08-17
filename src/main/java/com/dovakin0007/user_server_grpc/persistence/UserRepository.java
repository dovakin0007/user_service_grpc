package com.dovakin0007.user_server_grpc.persistence;

import com.dovakin0007.user_server_grpc.models.UserModel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<UserModel, String> {
}
