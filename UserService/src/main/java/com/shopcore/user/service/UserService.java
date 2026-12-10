package com.shopcore.user.service;

import com.shopcore.common.api.ConflictException;
import com.shopcore.events.Topics;
import com.shopcore.events.UserCreatedEvent;
import com.shopcore.user.dto.UserRequest;
import com.shopcore.user.dto.UserResponse;
import com.shopcore.user.dto.UserUpdateRequest;
import com.shopcore.user.exception.UserNotFoundException;
import com.shopcore.user.model.User;
import com.shopcore.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("user.usernameInUse", request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("user.emailInUse", request.email());
        }

        User user = User.builder()
                .name(request.name())
                .surname(request.surname())
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .build();

        User saved = userRepository.save(user);

        kafkaTemplate.send(
                Topics.USER_CREATED,
                String.valueOf(saved.getId()),
                new UserCreatedEvent(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getCreatedAt()));

        return UserResponse.from(saved);
    }

    public UserResponse updateUser(UserUpdateRequest request){
        User user = userRepository.findById(request.id()).orElseThrow(()-> new UserNotFoundException(request.id()));

        if (!user.getUsername().equals(request.username()) && userRepository.existsByUsername(request.username())) {
            throw new ConflictException("user.usernameInUse", request.username());
        }
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new ConflictException("user.emailInUse", request.email());
        }
        
        user.setName(request.name());
        user.setSurname(request.surname());
        user.setUsername(request.username());
        user.setEmail(request.email());
        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    public Page<UserResponse> getAllUsers(Pageable pageable){
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    public UserResponse getUser(Long id){
        User user = userRepository.findById(id).orElseThrow(()-> new UserNotFoundException(id));
        return UserResponse.from(user);
    }

    public void deleteUser(Long id){
        if(!userRepository.existsById(id)){
            throw  new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }
}
