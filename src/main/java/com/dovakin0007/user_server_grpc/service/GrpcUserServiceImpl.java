package com.dovakin0007.user_server_grpc.service;


import com.dovakin0007.user_server_grpc.models.UserModel;
import com.dovakin0007.user_server_grpc.persistence.UserRepository;
import com.dovakin0007.userservice.*;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EnableMongoAuditing
@GrpcService
public class GrpcUserServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    @Autowired
    private UserRepository userRepository;

    private final Map<String, UserModel> users = new HashMap<>(10, 0.9f);

    public String createUuid() {
        return UUID.randomUUID().toString();
    }

    @Override
    public void createUser(CreateUserRequest createUserRequest,
                           StreamObserver<CreateUserResponse> createUserResponseObserver) {
        String dateAsString = new Date().toString();
        var user = User.newBuilder()
                .setId(createUuid())
                .setEmail(createUserRequest.getEmail())
                .setName(createUserRequest.getName())
                .setCreatedAt(dateAsString)
                .setUpdatedAt(dateAsString).build();
//        users.put(user.getId(), user);
        var userEntity = UserModel.toEntity(user);
        userRepository.insert(userEntity);
        CreateUserResponse response = CreateUserResponse.newBuilder()
                .setUser(user)
                .build();

        createUserResponseObserver.onNext(response);
        createUserResponseObserver.onCompleted();
    }


    @Override
    public void listAllUser(Empty request, StreamObserver<ListUsersResponse> listUserResponseObserver) {
        var users_list = ListUsersResponse.newBuilder().addAllUsers(userRepository.findAll().stream().map(UserModel::toProto).toList()).build();
        listUserResponseObserver.onNext(users_list);
        listUserResponseObserver.onCompleted();
    }

    @Override
    public void getSpecificUser(GetUserRequest userRequest, StreamObserver<User> userResponse) {
        String user_id = userRequest.getId();
        var user = userRepository.findById(user_id);
        if (user.isPresent()) {
            userResponse.onNext(UserModel.toProto(user.get()));
            userResponse.onCompleted();
        } else {
            userResponse.onError(Status.NOT_FOUND.withDescription("the User Id wasn't found")
                    .asRuntimeException());
        }
    }

}
