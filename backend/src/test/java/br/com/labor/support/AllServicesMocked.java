package br.com.labor.support;

import br.com.labor.service.AuthService;
import br.com.labor.service.FieldValidationService;
import br.com.labor.service.FileStorageService;
import br.com.labor.service.PasswordResetService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Mocks every service used by the controllers, for slice tests that load all controllers at once
 * (OpenAPI export, security matrix). New services must be added here.
 */
public abstract class AllServicesMocked {

    @MockitoBean
    protected AuthService authService;
    @MockitoBean
    protected PasswordResetService passwordResetService;
    @MockitoBean
    protected FieldValidationService fieldValidationService;
    @MockitoBean
    protected FileStorageService fileStorageService;
}
