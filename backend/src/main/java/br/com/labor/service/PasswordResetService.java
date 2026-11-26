package br.com.labor.service;

import br.com.labor.dtos.auth.ForgotPasswordRequest;
import br.com.labor.dtos.auth.ResetPasswordRequest;

/** "Esqueceu sua senha?" flow (the legacy link pointed to "#"). */
public interface PasswordResetService {

    /** Always succeeds from the caller's point of view, so it cannot be used to discover e-mails. */
    void requestReset(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}
