import { z } from "zod";
import { PHONE_REGEX, isValidCnpj, isValidCpf, parseBrazilianDate } from "@/lib/validation/documents";

/** Same rules and messages as the backend request DTOs. */
const required = (label: string) => `O campo ${label} é obrigatório.`;

const PASSWORDS_DIFFER = { path: ["passwordConfirmation"], message: "As senhas não conferem." };
const passwordsMatch = (data: { password: string; passwordConfirmation: string }) =>
  data.password === data.passwordConfirmation;

const email = z
  .string()
  .trim()
  .min(1, required("e-mail"))
  .max(100, "O campo e-mail não pode conter mais de 100 caracteres.")
  .email("O formato do e-mail é inválido.");

const password = z
  .string()
  .min(1, required("senha"))
  .min(8, "Mínimo de 8 caracteres.")
  .max(72, "A senha deve conter entre 8 e 72 caracteres.");

const phone = z.string().min(1, required("telefone")).regex(PHONE_REGEX, "O telefone deve estar no formato (99) 99999-9999.");

export const loginSchema = z.object({
  email,
  password: z.string().min(1, required("senha")),
  rememberMe: z.boolean(),
});
export type LoginInput = z.infer<typeof loginSchema>;

export const workerRegisterSchema = z
  .object({
    name: z.string().trim().min(1, required("nome completo")).max(100, "O campo nome completo não pode conter mais de 100 caracteres."),
    username: z
      .string()
      .trim()
      .min(1, required("usuário"))
      .max(50, "O campo usuário não pode conter mais de 50 caracteres.")
      .regex(/^@?[A-Za-z0-9._]+$/, "O usuário pode conter apenas letras, números, ponto e sublinhado."),
    email,
    phone,
    birthDate: z
      .string()
      .min(1, required("data de nascimento"))
      .refine((value) => {
        const date = parseBrazilianDate(value);
        return date !== null && date < new Date();
      }, "A data de nascimento deve ser uma data passada."),
    cpf: z.string().min(1, required("CPF")).refine(isValidCpf, "O CPF informado é inválido."),
    password,
    passwordConfirmation: z.string(),
  })
  .refine(passwordsMatch, PASSWORDS_DIFFER);
export type WorkerRegisterInput = z.infer<typeof workerRegisterSchema>;

export const COMPANY_INDUSTRIES = ["Buffet e festas", "Restaurante", "Bar", "Casa de show"] as const;

export const companyRegisterSchema = z
  .object({
    name: z.string().trim().min(1, required("nome da empresa")).max(100, "O campo nome da empresa não pode conter mais de 100 caracteres."),
    industry: z.enum(COMPANY_INDUSTRIES, { error: required("ramo") }),
    email,
    phone,
    cnpj: z.string().min(1, required("CNPJ")).refine(isValidCnpj, "O CNPJ informado é inválido."),
    password,
    passwordConfirmation: z.string(),
  })
  .refine(passwordsMatch, PASSWORDS_DIFFER);
export type CompanyRegisterInput = z.infer<typeof companyRegisterSchema>;

export const forgotPasswordSchema = z.object({ email });
export type ForgotPasswordInput = z.infer<typeof forgotPasswordSchema>;

export const resetPasswordSchema = z
  .object({ token: z.string().min(1), password, passwordConfirmation: z.string() })
  .refine(passwordsMatch, PASSWORDS_DIFFER);
export type ResetPasswordInput = z.infer<typeof resetPasswordSchema>;
