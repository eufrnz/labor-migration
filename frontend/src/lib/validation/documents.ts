/** CPF/CNPJ check digits — same algorithm as the backend BrazilianDocuments (and the legacy rules). */
const CNPJ_WEIGHTS = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];

export const digitsOnly = (value: string) => value.replace(/\D/g, "");

const mod11 = (sum: number) => {
  const remainder = sum % 11;
  return remainder < 2 ? 0 : 11 - remainder;
};

const allSame = (digits: string) => /^(\d)\1*$/.test(digits);

export function isValidCpf(value: string): boolean {
  const d = digitsOnly(value);
  if (d.length !== 11 || allSame(d)) {
    return false;
  }
  const check = (length: number) => {
    let sum = 0;
    for (let i = 0; i < length; i++) {
      sum += Number(d[i]) * (length + 1 - i);
    }
    return mod11(sum);
  };
  return check(9) === Number(d[9]) && check(10) === Number(d[10]);
}

export function isValidCnpj(value: string): boolean {
  const d = digitsOnly(value);
  if (d.length !== 14 || allSame(d)) {
    return false;
  }
  const check = (length: number, offset: number) => {
    let sum = 0;
    for (let i = 0; i < length; i++) {
      sum += Number(d[i]) * CNPJ_WEIGHTS[i + offset];
    }
    return mod11(sum);
  };
  return check(12, 1) === Number(d[12]) && check(13, 0) === Number(d[13]);
}

export const PHONE_REGEX = /^\(\d{2}\) \d{4,5}-\d{4}$/;

/** dd/mm/yyyy → Date (or null when invalid). */
export function parseBrazilianDate(value: string): Date | null {
  const match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(value);
  if (!match) {
    return null;
  }
  const [, day, month, year] = match.map(Number);
  const date = new Date(year, month - 1, day);
  return date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day ? date : null;
}
