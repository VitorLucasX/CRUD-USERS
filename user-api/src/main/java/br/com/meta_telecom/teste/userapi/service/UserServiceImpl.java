package br.com.meta_telecom.teste.userapi.service;

import br.com.meta_telecom.teste.userapi.dto.UserDTO;
import br.com.meta_telecom.teste.userapi.exception.EmailAlreadyExistsException;
import br.com.meta_telecom.teste.userapi.exception.ResourceNotFoundException;
import br.com.meta_telecom.teste.userapi.model.User;
import br.com.meta_telecom.teste.userapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        userRepository.findByEmail(userDTO.getEmail()).ifPresent(user -> {
            throw new EmailAlreadyExistsException("Email já cadastrado: " + userDTO.getEmail());
        });

        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        User savedUser = userRepository.save(user);

        UserDTO responseDTO = new UserDTO();
        BeanUtils.copyProperties(savedUser, responseDTO);
        return responseDTO;
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map(user -> {
            UserDTO dto = new UserDTO();
            BeanUtils.copyProperties(user, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public UserDTO getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + id));
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    @Override
    public UserDTO updateUser(String id, UserDTO userDTO) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + id));

        // Verifica se o novo email já está em uso por outro usuário
        userRepository.findByEmail(userDTO.getEmail()).ifPresent(user -> {
            if (!user.getId().equals(id)) {
                throw new EmailAlreadyExistsException("Email já cadastrado: " + userDTO.getEmail());
            }
        });

        existingUser.setName(userDTO.getName());
        existingUser.setEmail(userDTO.getEmail());
        existingUser.setAge(userDTO.getAge());

        User updatedUser = userRepository.save(existingUser);
        UserDTO responseDTO = new UserDTO();
        BeanUtils.copyProperties(updatedUser, responseDTO);
        return responseDTO;
    }

    @Override
    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário não encontrado com o ID: " + id);
        }
        userRepository.deleteById(id);
    }
}
