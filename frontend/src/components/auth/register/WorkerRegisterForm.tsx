"use client";

import { useCallback, useRef, useState } from "react";
import { zodResolver } from "@hookform/resolvers/zod";
import { registerWorker } from "@/app/actions/auth";
import { TextField } from "@/components/ui/TextField";
import { MaskedTextField } from "@/components/auth/register/MaskedTextField";
import { InlineError, RegisterWizardLayout, StepBody, StepHeader } from "@/components/auth/register/RegisterWizardLayout";
import { useRegisterWizard } from "@/hooks/useRegisterWizard";
import { useDatepicker } from "@/hooks/useDatepicker";
import { MASKS } from "@/hooks/useInputMask";
import { workerRegisterSchema, type WorkerRegisterInput } from "@/lib/validation/auth-schemas";

/** Legacy workers/register.blade.php (5 steps). */
export function WorkerRegisterForm() {
  const wizard = useRegisterWizard<WorkerRegisterInput>({
    accountType: "WORKER",
    resolver: zodResolver(workerRegisterSchema),
    defaultValues: { name: "", username: "", email: "", phone: "", birthDate: "", cpf: "", password: "", passwordConfirmation: "" },
    stepFields: [["name", "username"], ["email"], ["phone"], ["birthDate", "cpf"], ["password", "passwordConfirmation"]],
    remoteFields: { username: "USERNAME", email: "EMAIL", phone: "PHONE", cpf: "CPF" },
    submit: registerWorker,
  });
  const { form, step, statusOf, validateRemote } = wizard;
  const errors = form.formState.errors;

  const birthDateRef = useRef<HTMLInputElement | null>(null);
  const setBirthDate = useCallback(
    (value: string) => form.setValue("birthDate", value, { shouldDirty: true, shouldValidate: true }),
    [form],
  );
  const [today] = useState(() => new Date());
  useDatepicker(birthDateRef, setBirthDate, { maxDate: today });

  return (
    <RegisterWizardLayout
      step={step}
      canContinue={wizard.canContinue}
      submitting={wizard.submitting}
      submitLabel="Criar Conta"
      navigationClassName="navigation-area"
      onBack={wizard.back}
      onNext={wizard.next}
      onSubmit={wizard.submit}
    >
      <StepBody visible={step === 1}>
        <StepHeader title="Informações pessoais" description="Precisamos saber mais sobre você." />
        <TextField label="Nome Completo" type="text" placeholder="Insira seu nome completo" status={statusOf("name")} {...form.register("name")} />
        <MaskedTextField
          form={form}
          name="username"
          label="Usuário"
          mask={MASKS.username}
          placeholder="Crie seu @"
          status={statusOf("username")}
          onBlur={() => validateRemote("username")}
        />
        <InlineError message={errors.username?.message} />
      </StepBody>

      <StepBody visible={step === 2}>
        <StepHeader title="Adicione seu e-mail" description="Ele será seu principal meio de login, contato e recuperação de senha." />
        <TextField
          label="E-Mail"
          type="email"
          placeholder="Crie seu @"
          status={statusOf("email")}
          {...form.register("email", { onBlur: () => validateRemote("email") })}
        />
      </StepBody>

      <StepBody visible={step === 3}>
        <StepHeader
          title="Adicione seu telefone"
          description="Usaremos seu número para verificações de segurança e para manter sua conta protegida."
        />
        <MaskedTextField
          form={form}
          name="phone"
          label="Telefone"
          type="tel"
          mask={MASKS.phone}
          placeholder="(00)00000-0000"
          status={statusOf("phone")}
          onBlur={() => validateRemote("phone")}
        />
      </StepBody>

      <StepBody visible={step === 4}>
        <StepHeader
          title="Para sua segurança"
          description="Esses dados são essenciais para a segurança do seu perfil e para validar suas candidaturas futuras."
        />
        <MaskedTextField
          form={form}
          name="birthDate"
          label="Data de Nascimento"
          mask={MASKS.date}
          placeholder="00/00/0000"
          status={statusOf("birthDate")}
          extraRef={birthDateRef}
        />
        <InlineError message={errors.birthDate?.message} />
        <MaskedTextField
          form={form}
          name="cpf"
          label="CPF"
          mask={MASKS.cpf}
          placeholder="000.000.000-00"
          inputMode="numeric"
          status={statusOf("cpf")}
          onBlur={() => validateRemote("cpf")}
        />
      </StepBody>

      <StepBody visible={step === 5}>
        <StepHeader
          title="Crie sua senha de acesso"
          description="Escolha uma senha forte com letras, números e símbolos. Esta será a chave para proteger sua conta."
        />
        <div>
          <TextField label="Senha" type="password" placeholder="*******" status={statusOf("password")} {...form.register("password")} />
          <InlineError message={errors.password?.message} />
        </div>
        <div>
          <TextField
            label="Confirme sua senha"
            type="password"
            placeholder="*******"
            status={statusOf("passwordConfirmation")}
            {...form.register("passwordConfirmation")}
          />
          <InlineError message={errors.passwordConfirmation?.message} />
        </div>
      </StepBody>
    </RegisterWizardLayout>
  );
}
