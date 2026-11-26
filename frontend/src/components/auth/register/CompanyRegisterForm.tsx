"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { registerCompany } from "@/app/actions/auth";
import { TextField } from "@/components/ui/TextField";
import { MaskedTextField } from "@/components/auth/register/MaskedTextField";
import { InlineError, RegisterWizardLayout, StepBody, StepHeader } from "@/components/auth/register/RegisterWizardLayout";
import { useRegisterWizard } from "@/hooks/useRegisterWizard";
import { MASKS } from "@/hooks/useInputMask";
import { COMPANY_INDUSTRIES, companyRegisterSchema, type CompanyRegisterInput } from "@/lib/validation/auth-schemas";

const SELECT_CLASSES =
  "bg-gray-50/85 backdrop-blur-md border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-blue-500 focus:border-blue-500 block w-full p-2.5 dark:bg-gray-700/85 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-blue-500 dark:focus:border-blue-500 placeholder:text-neutral-400 disabled:opacity-50 disabled:bg-gray-200 dark:disabled:bg-gray-800 dark:disabled:text-gray-500";

/** Legacy enterprises/register.blade.php (5 steps). */
export function CompanyRegisterForm() {
  const wizard = useRegisterWizard<CompanyRegisterInput>({
    accountType: "COMPANY",
    resolver: zodResolver(companyRegisterSchema),
    defaultValues: { name: "", email: "", phone: "", cnpj: "", password: "", passwordConfirmation: "" },
    stepFields: [["name", "industry"], ["email"], ["phone"], ["cnpj"], ["password", "passwordConfirmation"]],
    remoteFields: { email: "EMAIL", phone: "PHONE", cnpj: "CNPJ" },
    submit: registerCompany,
  });
  const { form, step, statusOf, validateRemote } = wizard;
  const errors = form.formState.errors;

  return (
    <RegisterWizardLayout
      step={step}
      canContinue={wizard.canContinue}
      submitting={wizard.submitting}
      submitLabel="Criar Conta Empresarial"
      navigationClassName="mt-6"
      onBack={wizard.back}
      onNext={wizard.next}
      onSubmit={wizard.submit}
    >
      <StepBody visible={step === 1}>
        <StepHeader title="Informações" description="Precisamos saber mais sobre sua empresa." />
        <TextField label="Nome da Empresa" type="text" placeholder="Nome Fantasia" status={statusOf("name")} {...form.register("name")} />
        <div>
          <label htmlFor="industry" className="block mb-2 text-sm font-medium text-gray-900 dark:text-white">
            Ramo da empresa
          </label>
          <select id="industry" className={SELECT_CLASSES} defaultValue="" {...form.register("industry")}>
            <option value="">Selecione o ramo de sua empresa</option>
            {COMPANY_INDUSTRIES.map((industry) => (
              <option key={industry} value={industry}>
                {industry}
              </option>
            ))}
          </select>
        </div>
      </StepBody>

      <StepBody visible={step === 2}>
        <StepHeader title="Adicione o e-mail" description="Ele será seu principal meio de login, contato e recuperação de senha." />
        <TextField
          label="E-mail"
          type="email"
          placeholder="empresa@email.com"
          status={statusOf("email")}
          {...form.register("email", { onBlur: () => validateRemote("email") })}
        />
      </StepBody>

      <StepBody visible={step === 3}>
        <StepHeader
          title="Adicione o telefone"
          description="Usaremos seu número para verificações de segurança e para manter sua conta protegida."
        />
        <MaskedTextField
          form={form}
          name="phone"
          label="Telefone"
          type="tel"
          mask={MASKS.phone}
          placeholder="(00) 00000-0000"
          status={statusOf("phone")}
          onBlur={() => validateRemote("phone")}
        />
      </StepBody>

      <StepBody visible={step === 4}>
        <StepHeader title="Documentação" description="Insira o CNPJ da empresa." />
        <MaskedTextField
          form={form}
          name="cnpj"
          label="CNPJ"
          mask={MASKS.cnpj}
          placeholder="00.000.000/0000-00"
          inputMode="numeric"
          status={statusOf("cnpj")}
          onBlur={() => validateRemote("cnpj")}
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
