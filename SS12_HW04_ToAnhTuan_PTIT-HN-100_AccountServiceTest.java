package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.dto.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.AccountRegistrationResponse;
import com.abcbank.ekyc.entity.Account;
import com.abcbank.ekyc.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountRegistrationRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new AccountRegistrationRequest();
        validRequest.setFullName("Nguyễn Văn A");
        validRequest.setPhone("0912345678");
        validRequest.setEmail("a.nguyen@test.com");
        validRequest.setCitizenId("001090123456");
        validRequest.setDob(LocalDate.of(2000, 1, 1)); // Đủ 18 tuổi
    }

    @Test
    void registerAccount_Success() {
        // Arrange
        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);
        when(accountRepository.existsByPhone(anyString())).thenReturn(false);

        Account mockSavedAccount = new Account();
        mockSavedAccount.setId(1L);
        mockSavedAccount.setAccountNumber("9912345678");
        mockSavedAccount.setStatus("ACTIVE");

        when(accountRepository.save(any(Account.class))).thenReturn(mockSavedAccount);

        // Act
        AccountRegistrationResponse response = accountService.registerAccount(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals("9912345678", response.getAccountNumber());
        assertEquals("ACTIVE", response.getStatus());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void registerAccount_Fail_CitizenIdExists() {
        // Arrange
        when(accountRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.registerAccount(validRequest);
        });

        assertEquals("Số CCCD đã tồn tại trong hệ thống.", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void registerAccount_Fail_PhoneExists() {
        // Arrange
        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.registerAccount(validRequest);
        });

        assertEquals("Số điện thoại đã được sử dụng.", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void registerAccount_Fail_Under18() {
        // Arrange
        validRequest.setDob(LocalDate.now().minusYears(15)); // Khách hàng 15 tuổi

        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);
        when(accountRepository.existsByPhone(anyString())).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.registerAccount(validRequest);
        });

        assertEquals("Khách hàng chưa đủ 18 tuổi. Không thể mở tài khoản.", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void registerAccount_Success_Exactly18() {
        // Arrange
        validRequest.setDob(LocalDate.now().minusYears(18)); // Khách hàng vừa tròn 18 tuổi

        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);
        when(accountRepository.existsByPhone(anyString())).thenReturn(false);

        Account mockSavedAccount = new Account();
        mockSavedAccount.setId(2L);
        mockSavedAccount.setAccountNumber("9987654321");
        mockSavedAccount.setStatus("ACTIVE");

        when(accountRepository.save(any(Account.class))).thenReturn(mockSavedAccount);

        // Act
        AccountRegistrationResponse response = accountService.registerAccount(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals("ACTIVE", response.getStatus());
        verify(accountRepository, times(1)).save(any(Account.class));
    }
}
