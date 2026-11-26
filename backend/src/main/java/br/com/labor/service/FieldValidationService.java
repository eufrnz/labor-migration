package br.com.labor.service;

import br.com.labor.dtos.validation.FieldValidationRequest;
import br.com.labor.dtos.validation.FieldValidationResponse;

/** Live validation used by the sign-up wizard while the user types. */
public interface FieldValidationService {

    FieldValidationResponse validate(FieldValidationRequest request, String clientIp);
}
