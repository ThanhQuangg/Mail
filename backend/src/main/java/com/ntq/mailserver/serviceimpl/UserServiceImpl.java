package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.config.AESUtil;
import com.ntq.mailserver.dto.UsersDTO;
import com.ntq.mailserver.entity.OfficeManagers;
import com.ntq.mailserver.entity.StorageUsage;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.enums.Role;
import com.ntq.mailserver.repository.EmailAliasesRepository;
import com.ntq.mailserver.repository.OfficeManagerRepository;
import com.ntq.mailserver.repository.StorageUsageRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final AESUtil aesUtil;

    @Autowired
    public UserServiceImpl(AESUtil aesUtil) {
        this.aesUtil = aesUtil;
    }
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OfficeManagerRepository officeManagerRepository;

    @Autowired
    private EmailAliasesRepository emailAliasesRepository;



    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StorageUsageRepository storageUsageRepository;

    @Value("${aes.secret-key}")
    private String aesSecretKey;

    @Value("${aes.iv}")
    private String aesIv;

    @Override
    public UsersDTO createUser(UsersDTO usersDTO) {
        // Kiểm tra username đã tồn tại
        if (userRepository.existsByUsername(usersDTO.getUsername())) {
            logger.error("Username already exists: {}", usersDTO.getUsername());
            throw new RuntimeException("Username already exists: " + usersDTO.getUsername());
        }

        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(usersDTO.getEmail())) {
            logger.error("Email already exists: {}", usersDTO.getEmail());
            throw new RuntimeException("Email already exists: " + usersDTO.getEmail());
        }

        // Kiểm tra email không tồn tại trong email_aliases
        if (emailAliasesRepository.existsByAliasEmail(usersDTO.getEmail())) {
            logger.error("Email {} is already used as an alias", usersDTO.getEmail());
            throw new RuntimeException("Email is already used as an alias: " + usersDTO.getEmail());
        }

        // Tạo entity Users
        Users user = new Users();
        user.setUsername(usersDTO.getUsername());

        if (usersDTO.getPassword() != null && !usersDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(usersDTO.getPassword()));
        } else {
            logger.error("Password is required for user: {}", usersDTO.getUsername());
            throw new RuntimeException("Password is required");
        }

        user.setEmail(usersDTO.getEmail());
        user.setRole(usersDTO.getRole() != null ? usersDTO.getRole() : Role.USER);
        user.setIsActive(usersDTO.getActive() != null ? usersDTO.getActive() : true);
        user.setCreatedAt(LocalDateTime.now());
        user.setEmailVerified(usersDTO.getEmailVerified() != null ? usersDTO.getEmailVerified() : false);
        user.setAlternateEmail(usersDTO.getAlternateEmail());
        user.setOfficeId(usersDTO.getOfficeId());
        user.setPositionId(usersDTO.getPositionId());
        user.setRefId(usersDTO.getRefId());

        // Mã hóa và lưu SMTP password (nếu có)
        if (usersDTO.getSmtpPassword() != null && !usersDTO.getSmtpPassword().isEmpty()) {
            try {
                SecretKeySpec keySpec = new SecretKeySpec(aesSecretKey.getBytes(), "AES");
                IvParameterSpec ivSpec = new IvParameterSpec(aesIv.getBytes());
                String encrypted = aesUtil.encrypt(usersDTO.getSmtpPassword());
                user.setSmtpPassword(encrypted);
            } catch (Exception e) {
                throw new RuntimeException("Failed to encrypt SMTP password", e);
            }
        }

        // Lưu người dùng vào cơ sở dữ liệu
        Users savedUser = userRepository.save(user);

        // Tự động tạo bản ghi trong storage_usage
        try {
            StorageUsage storageUsage = new StorageUsage();
            storageUsage.setUserId(savedUser);
            storageUsage.setUsedSpace(0L);
            storageUsage.setEmailCount(0);
            storageUsage.setAllocatedSpace(5L * 1024 * 1024 * 1024); // 5GB
            storageUsageRepository.save(storageUsage);
            logger.info("Created storage usage for userId: {}", savedUser.getUserId());
        } catch (Exception e) {
            logger.error("Failed to save storage usage for userId: {}: {}",
                    savedUser.getUserId(), e.getMessage());
            throw new RuntimeException("Failed to save storage usage", e);
        }

        return toDTO(savedUser);
    }

    @Override
    public UsersDTO findByRefId(String refId) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new NoSuchElementException("User not found with refId: " + refId));

        return toDTO(user);
    }



    public Users getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthenticated");
        }

        String refId = (String) authentication.getPrincipal();

        return userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found for refId: " + refId
                ));
    }


    @Override
    public UsersDTO updateUser(String refId, UsersDTO usersDTO) {
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        // Kiểm tra username mới
        if (!user.getUsername().equals(usersDTO.getUsername()) &&
                userRepository.existsByUsername(usersDTO.getUsername())) {
            logger.error("Username already exists: {}", usersDTO.getUsername());
            throw new RuntimeException("Username already exists: " + usersDTO.getUsername());
        }

        // Kiểm tra email mới
        if (!user.getEmail().equals(usersDTO.getEmail()) &&
                userRepository.existsByEmail(usersDTO.getEmail())) {
            logger.error("Email already exists: {}", usersDTO.getEmail());
            throw new RuntimeException("Email already exists: " + usersDTO.getEmail());
        }

        // Kiểm tra email mới không tồn tại trong email_aliases
        if (!user.getEmail().equals(usersDTO.getEmail()) &&
                emailAliasesRepository.existsByAliasEmail(usersDTO.getEmail())) {
            logger.error("Email {} is already used as an alias", usersDTO.getEmail());
            throw new RuntimeException("Email is already used as an alias: " + usersDTO.getEmail());
        }

        user.setUsername(usersDTO.getUsername());
        user.setEmail(usersDTO.getEmail());
        user.setAlternateEmail(usersDTO.getAlternateEmail());
        user.setRole(usersDTO.getRole());
        user.setIsActive(usersDTO.getActive());
        user.setEmailVerified(usersDTO.getEmailVerified());
        user.setUpdatedAt(LocalDateTime.now());
        user.setOfficeId(usersDTO.getOfficeId());
        user.setPositionId(usersDTO.getPositionId());

        // Mã hóa và cập nhật password (nếu có)
        if (usersDTO.getPassword() != null && !usersDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(usersDTO.getPassword()));
        }

        // Mã hóa và cập nhật SMTP password (nếu có)
        if (usersDTO.getSmtpPassword() != null && !usersDTO.getSmtpPassword().isEmpty()) {
            try {
                String encrypted = aesUtil.encrypt(usersDTO.getSmtpPassword());
                user.setSmtpPassword(encrypted);
            } catch (Exception e) {
                logger.error("Failed to encrypt SMTP password for user: {}", refId);
                throw new RuntimeException("Failed to encrypt SMTP password", e);
            }
        }

        Users updatedUser = userRepository.save(user);
        return toDTO(updatedUser);
    }

    @Override
    public void deleteUser(Integer userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        user.setDeletedAt(LocalDateTime.now());
        user.setIsActive(false);
        userRepository.save(user);
        logger.info("Deleted userId: {}", userId);
    }

    @Override
    public UsersDTO getUserById(Integer userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        return toDTO(user);
    }

    @Override
    public Page<UsersDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    public UsersDTO getOfficeManagerByUserId(Integer userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        Integer officeId = user.getOfficeId();
        if (officeId == null) {
            logger.error("UserId {} does not belong to any office", userId);
            throw new RuntimeException("User does not belong to any office");
        }

        OfficeManagers officeManager = officeManagerRepository.findByOfficeId(officeId)
                .orElseThrow(() -> new RuntimeException("No office manager found for office ID: " + officeId));

        Users manager = userRepository.findById(officeManager.getUserId())
                .orElseThrow(() -> new RuntimeException("Office manager not found with ID: " + officeManager.getUserId()));

        return toDTO(manager);
    };

    @Override
    public UsersDTO getMyOfficeManager() {
        Users currentUser = getCurrentUserEntity();

        Integer officeId = currentUser.getOfficeId();
        if (officeId == null) {
            throw new RuntimeException("User does not belong to any office");
        }

        OfficeManagers officeManager = officeManagerRepository
                .findByOfficeId(officeId)
                .orElseThrow(() ->
                        new RuntimeException("No office manager for officeId: " + officeId)
                );

        Users manager = userRepository.findById(officeManager.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("Office manager not found")
                );

        return toDTO(manager);
    }


    private UsersDTO toDTO(Users user) {
        UsersDTO dto = new UsersDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());

        dto.setEmail(user.getEmail());
        dto.setAlternateEmail(user.getAlternateEmail());
        dto.setEmailVerified(user.getEmailVerified());
        dto.setRole(user.getRole());
        dto.setActive(user.getIsActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setOfficeId(user.getOfficeId());
        dto.setPositionId(user.getPositionId());
        return dto;
    }
}